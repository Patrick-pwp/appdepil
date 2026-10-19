package br.com.appdepil.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.appdepil.form.ClientForm;
import br.com.appdepil.form.ProcedureForm;
import br.com.appdepil.form.RegistrationForm;
import br.com.appdepil.model.Appointment;
import br.com.appdepil.model.AppointmentSource;
import br.com.appdepil.model.AppointmentStatus;
import br.com.appdepil.model.Client;
import br.com.appdepil.model.Procedure;
import br.com.appdepil.model.Studio;
import br.com.appdepil.support.RecordingEmailSender;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(RecordingEmailSender.Config.class)
class AgendamentoIntegrationTest {

	@Autowired StudioService studios;
	@Autowired ClientService clients;
	@Autowired ProcedureService procedures;
	@Autowired AppointmentService appointments;
	@Autowired AvailabilityService availability;
	@Autowired PublicBookingService booking;
	@Autowired VerificationService verification;
	@Autowired RecordingEmailSender mail;
	@Autowired br.com.appdepil.repository.StudioRepository studioRepository;

	private static int seq = 0;

	private Studio studio;
	private Client client;
	private Procedure waxing;
	/** Próxima segunda-feira daqui a pelo menos 2 semanas: dentro do expediente padrão, no futuro. */
	private LocalDate monday;

	@BeforeEach
	void setUp() {
		studio = newStudio();
		client = newClient(studio, "Maria", "11 91234-5678");
		waxing = newProcedure(studio, "Depilação pernas", "80.00", "20.00", 60);
		monday = LocalDate.now().plusDays(14);
		while (monday.getDayOfWeek().getValue() != 1) {
			monday = monday.plusDays(1);
		}
	}

	private Studio newStudio() {
		int n = ++seq + (int) (System.nanoTime() % 100000);
		RegistrationForm f = new RegistrationForm();
		f.setName("Profissional " + n);
		f.setEmail("pro" + n + "@teste.com");
		f.setPhone("11 98888-7777");
		f.setPassword("senha12345");
		f.setStudioName("Espaco " + n);
		f.setSlug("espaco-" + n);
		Studio s = studios.register(f);
		verification.verify(mail.lastVerificationToken(f.getEmail())); // RF-04: página pública só após verificar
		return studioRepository.findById(s.getId()).orElseThrow();
	}

	private Client newClient(Studio s, String name, String phone) {
		ClientForm f = new ClientForm();
		f.setName(name);
		f.setPhone(phone);
		return clients.save(s.getId(), f);
	}

	private Procedure newProcedure(Studio s, String name, String price, String cost, int minutes) {
		ProcedureForm f = new ProcedureForm();
		f.setName(name);
		f.setPrice(new BigDecimal(price));
		f.setCost(new BigDecimal(cost));
		f.setDurationMinutes(minutes);
		return procedures.save(s.getId(), f);
	}

	private Appointment book(LocalTime time) {
		return appointments.create(studio.getId(), client.getId(), waxing.getId(), monday.atTime(time),
				AppointmentSource.PAINEL, null);
	}

	@Test
	void cadastroCriaGradePadraoDeHorarios() {
		assertThat(studios.hoursForm(studio.getId()).getDays()).hasSize(7);
		assertThat(availability.slotsFor(studio, waxing, monday)).contains(LocalTime.of(9, 0)).doesNotContain(LocalTime.of(12, 0));
	}

	@Test
	void naoPermiteDoisCadastrosComMesmoEmailOuSlug() {
		RegistrationForm f = new RegistrationForm();
		f.setName("Outra");
		f.setEmail(studio.getUser().getEmail());
		f.setPhone("11 98888-7777");
		f.setPassword("senha12345");
		f.setStudioName("Outro");
		assertThatThrownBy(() -> studios.register(f)).isInstanceOf(BusinessException.class).hasMessageContaining("e-mail");
		f.setEmail("novo" + System.nanoTime() + "@teste.com");
		f.setSlug(studio.getSlug());
		assertThatThrownBy(() -> studios.register(f)).isInstanceOf(BusinessException.class).hasMessageContaining("endereço");
	}

	@Test
	void atendimentoCongelaPrecoCustoEDuracao() {
		Appointment a = book(LocalTime.of(9, 0));
		ProcedureForm change = procedures.toForm(waxing);
		change.setPrice(new BigDecimal("150.00"));
		change.setDurationMinutes(90);
		procedures.save(studio.getId(), change);

		Appointment reloaded = appointments.find(studio.getId(), a.getId());
		assertThat(reloaded.getPriceCents()).isEqualTo(8000);
		assertThat(reloaded.getCostCents()).isEqualTo(2000);
		assertThat(reloaded.getDurationMinutes()).isEqualTo(60);
		assertThat(reloaded.getProfitCents()).isEqualTo(6000);
	}

	/** A-01: 60 min às 10:00 bloqueia 10:30 (não é igualdade de horário). */
	@Test
	void bloqueiaSobreposicaoPorIntervalo() {
		book(LocalTime.of(10, 0));
		assertThatThrownBy(() -> book(LocalTime.of(10, 30))).isInstanceOf(BusinessException.class)
				.hasMessageContaining("intervalo");
		assertThatThrownBy(() -> book(LocalTime.of(9, 30))).isInstanceOf(BusinessException.class);
		assertThat(book(LocalTime.of(11, 0))).isNotNull(); // encostado, sem sobrepor
		assertThat(book(LocalTime.of(9, 0))).isNotNull();
	}

	@Test
	void cancelamentoLiberaOHorario() {
		Appointment a = book(LocalTime.of(10, 0));
		appointments.changeStatus(studio.getId(), a.getId(), AppointmentStatus.CANCELADO, "desistiu");
		assertThat(book(LocalTime.of(10, 0))).isNotNull();
	}

	@Test
	void naoAgendaNoPassado() {
		assertThatThrownBy(() -> appointments.create(studio.getId(), client.getId(), waxing.getId(),
				LocalDateTime.now().minusDays(1), AppointmentSource.PAINEL, null)).isInstanceOf(BusinessException.class)
				.hasMessageContaining("passado");
	}

	@Test
	void respeitaMaquinaDeEstadosEnaoMarcaRealizadoNoFuturo() {
		Appointment a = book(LocalTime.of(9, 0));
		assertThatThrownBy(() -> appointments.changeStatus(studio.getId(), a.getId(), AppointmentStatus.REALIZADO, null))
				.isInstanceOf(BusinessException.class).hasMessageContaining("ainda não aconteceu");
		appointments.changeStatus(studio.getId(), a.getId(), AppointmentStatus.CANCELADO, null);
		assertThatThrownBy(() -> appointments.changeStatus(studio.getId(), a.getId(), AppointmentStatus.AGENDADO, null))
				.isInstanceOf(BusinessException.class);
	}

	@Test
	void pagoEhIndependenteDoStatus() {
		Appointment a = book(LocalTime.of(9, 0));
		Appointment paid = appointments.setPaid(studio.getId(), a.getId(), true);
		assertThat(paid.isPaid()).isTrue();
		assertThat(paid.getStatus()).isEqualTo(AppointmentStatus.AGENDADO);
	}

	/** RN-01: nenhuma conta enxerga dado de outra. */
	@Test
	void isolamentoEntreContas() {
		Studio other = newStudio();
		Appointment mine = book(LocalTime.of(9, 0));

		assertThatThrownBy(() -> appointments.find(other.getId(), mine.getId())).isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> clients.get(other.getId(), client.getId())).isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> procedures.get(other.getId(), waxing.getId())).isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> appointments.changeStatus(other.getId(), mine.getId(), AppointmentStatus.CANCELADO, null))
				.isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> appointments.create(other.getId(), client.getId(), waxing.getId(),
				monday.atTime(14, 0), AppointmentSource.PAINEL, null)).isInstanceOf(BusinessException.class);
		assertThat(clients.search(other.getId(), null, 0).getContent()).isEmpty();
		assertThat(procedures.list(other.getId())).isEmpty();
	}

	@Test
	void telefoneUnicoPorConta() {
		assertThatThrownBy(() -> newClient(studio, "Duplicada", "(11) 91234-5678")).isInstanceOf(BusinessException.class)
				.hasMessageContaining("telefone");
		Studio other = newStudio();
		assertThat(newClient(other, "Maria", "(11) 91234-5678")).isNotNull(); // outra conta pode ter o mesmo telefone
	}

	@Test
	void solicitacaoPublicaNasceComoPendenteEreaproveitaClienteDoMesmoTelefone() {
		Appointment a = booking.request(studio, waxing.getId(), monday, LocalTime.of(10, 0), "Maria Silva",
				"(11) 91234-5678", "10.0.0.1");
		assertThat(a.getStatus()).isEqualTo(AppointmentStatus.PENDENTE);
		assertThat(a.getSource()).isEqualTo(AppointmentSource.PUBLICO);
		assertThat(a.getClient().getId()).isEqualTo(client.getId());
		// o pendente reserva o horário
		assertThat(availability.slotsFor(studio, waxing, monday)).doesNotContain(LocalTime.of(10, 0), LocalTime.of(10, 30));
		// e pode ser confirmado
		assertThat(appointments.changeStatus(studio.getId(), a.getId(), AppointmentStatus.AGENDADO, null).getStatus())
				.isEqualTo(AppointmentStatus.AGENDADO);
	}

	@Test
	void solicitacaoPublicaSoAceitaHorarioOferecido() {
		// 12:00 cai no almoço do expediente padrão
		assertThatThrownBy(() -> booking.request(studio, waxing.getId(), monday, LocalTime.of(12, 0), "Ana",
				"11 97777-6666", "10.0.0.2")).isInstanceOf(BusinessException.class).hasMessageContaining("disponível");
		// procedimento oculto/ inativo não pode ser agendado
		ProcedureForm hidden = procedures.toForm(waxing);
		hidden.setActive(false);
		procedures.save(studio.getId(), hidden);
		assertThatThrownBy(() -> booking.request(studio, waxing.getId(), monday, LocalTime.of(10, 0), "Ana",
				"11 97777-6666", "10.0.0.2")).isInstanceOf(BusinessException.class);
	}

	@Test
	void solicitacaoPublicaTemLimiteDePendentesPorTelefone() {
		for (int i = 0; i < 3; i++) {
			booking.request(studio, waxing.getId(), monday, LocalTime.of(9 + i, 0), "Bia", "11 95555-4444", "10.0.0." + (10 + i));
		}
		assertThatThrownBy(() -> booking.request(studio, waxing.getId(), monday, LocalTime.of(14, 0), "Bia",
				"11 95555-4444", "10.0.0.20")).isInstanceOf(BusinessException.class).hasMessageContaining("aguardando");
	}

	@Test
	void bloqueioDaAgendaRemoveHorariosEImpedeAgendamento() {
		var block = new br.com.appdepil.form.BlockForm();
		block.setStartsAt(monday.atTime(9, 0));
		block.setEndsAt(monday.atTime(11, 0));
		studios.addBlock(studio.getId(), block);
		assertThat(availability.slotsFor(studio, waxing, monday)).doesNotContain(LocalTime.of(9, 0), LocalTime.of(10, 0));
		assertThatThrownBy(() -> book(LocalTime.of(10, 0))).isInstanceOf(BusinessException.class).hasMessageContaining("bloqueado");
	}

	@Test
	void isolamentoDeHorariosEBloqueios() {
		Studio other = newStudio();
		var block = new br.com.appdepil.form.BlockForm();
		block.setStartsAt(monday.atTime(9, 0));
		block.setEndsAt(monday.atTime(10, 0));
		Long blockId = studios.addBlock(studio.getId(), block).getId();

		// outra conta não remove nem enxerga o bloqueio
		assertThatThrownBy(() -> studios.removeBlock(other.getId(), blockId)).isInstanceOf(BusinessException.class);
		assertThat(studios.upcomingBlocks(other.getId())).isEmpty();
		assertThat(studios.upcomingBlocks(studio.getId())).hasSize(1);

		// alterar os horários de uma conta não mexe nos da outra
		var otherHours = studios.hoursForm(other.getId());
		otherHours.getDays().forEach(d -> d.setClosed(true));
		studios.saveHours(other.getId(), otherHours);
		assertThat(studios.hoursForm(studio.getId()).getDays()).filteredOn(d -> !d.isClosed()).hasSize(5);
		assertThat(availability.slotsFor(other, waxing, monday)).isEmpty();
	}

	@Test
	void paginaPublicaExigeEmailVerificado() {
		RegistrationForm f = new RegistrationForm();
		f.setName("Nova");
		f.setEmail("nova" + System.nanoTime() + "@teste.com");
		f.setPhone("11 98888-7777");
		f.setPassword("senha12345");
		f.setStudioName("Studio Nova " + System.nanoTime());
		Studio created = studios.register(f);

		assertThat(created.getStatus()).isEqualTo(br.com.appdepil.model.StudioStatus.AGUARDANDO_VERIFICACAO);
		assertThatThrownBy(() -> studios.getBySlug(created.getSlug())).isInstanceOf(NotFoundException.class);
		assertThatThrownBy(() -> booking.request(created, waxing.getId(), monday, LocalTime.of(10, 0), "Ana",
				"11 97777-6666", "10.9.9.9")).isInstanceOf(NotFoundException.class);

		verification.verify(mail.lastVerificationToken(f.getEmail()));
		assertThat(studios.getBySlug(created.getSlug()).getStatus()).isEqualTo(br.com.appdepil.model.StudioStatus.ATIVO);
	}

	@Test
	void tokenDeVerificacaoNaoPodeSerReutilizadoNemInventado() {
		String email = studio.getUser().getEmail();
		String used = mail.lastVerificationToken(email); // já consumido no newStudio()
		assertThatThrownBy(() -> verification.verify(used)).isInstanceOf(BusinessException.class).hasMessageContaining("inválido");
		assertThatThrownBy(() -> verification.verify("token-que-nao-existe")).isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> verification.verify(null)).isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> verification.resend(studio.getUser().getId())).isInstanceOf(BusinessException.class)
				.hasMessageContaining("já foi confirmado");
	}

	/** A-04: requisições simultâneas para o mesmo horário — só uma pode vencer. */
	@Test
	void concorrenciaNoMesmoHorarioGravaApenasUmAtendimento() throws Exception {
		int threads = 8;
		ExecutorService pool = Executors.newFixedThreadPool(threads);
		CountDownLatch start = new CountDownLatch(1);
		AtomicInteger ok = new AtomicInteger();
		var futures = IntStream.range(0, threads).mapToObj(i -> pool.submit(() -> {
			start.await();
			try {
				book(LocalTime.of(15, 0));
				ok.incrementAndGet();
			} catch (BusinessException | org.springframework.dao.DataAccessException expected) {
				// perdeu a corrida
			}
			return null;
		})).toList();
		start.countDown();
		for (var f : futures) {
			f.get();
		}
		pool.shutdown();
		assertThat(ok.get()).isEqualTo(1);
		assertThat(appointments.forDay(studio, monday).stream().filter(a -> a.getStatus().isActive())).hasSize(1);
	}
}
