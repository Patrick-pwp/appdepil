package br.com.appdepil.service;

import br.com.appdepil.model.Appointment;
import br.com.appdepil.model.AppointmentSource;
import br.com.appdepil.model.AppointmentStatus;
import br.com.appdepil.model.Client;
import br.com.appdepil.model.Procedure;
import br.com.appdepil.model.Studio;
import br.com.appdepil.repository.AppointmentRepository;
import br.com.appdepil.repository.ClientRepository;
import br.com.appdepil.repository.ProcedureRepository;
import br.com.appdepil.repository.ScheduleBlockRepository;
import br.com.appdepil.repository.StudioRepository;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

	private final AppointmentRepository appointments;
	private final StudioRepository studios;
	private final ProcedureRepository procedures;
	private final ClientRepository clients;
	private final ScheduleBlockRepository blocks;
	private final AvailabilityService availability;

	public AppointmentService(AppointmentRepository appointments, StudioRepository studios,
			ProcedureRepository procedures, ClientRepository clients, ScheduleBlockRepository blocks,
			AvailabilityService availability) {
		this.appointments = appointments;
		this.studios = studios;
		this.procedures = procedures;
		this.clients = clients;
		this.blocks = blocks;
		this.availability = availability;
	}

	/**
	 * Cria um atendimento. A linha do studio é travada durante a transação, então duas
	 * requisições simultâneas para o mesmo horário são serializadas e a segunda vê a primeira (A-04).
	 */
	@Transactional
	public Appointment create(Long studioId, Long clientId, Long procedureId, LocalDateTime start,
			AppointmentSource source, String notes) {
		Studio studio = studios.lockById(studioId).orElseThrow(() -> new BusinessException("Conta não encontrada."));
		Procedure procedure = procedures.findByIdAndStudioId(procedureId, studioId)
				.filter(Procedure::isActive).orElseThrow(() -> new BusinessException("Procedimento inválido."));
		Client client = clients.findByIdAndStudioId(clientId, studioId)
				.orElseThrow(() -> new BusinessException("Cliente inválida."));
		if (start == null) {
			throw new BusinessException("Informe data e hora.");
		}
		Instant startsAt = start.atZone(studio.zone()).toInstant();
		Instant endsAt = startsAt.plus(Duration.ofMinutes(procedure.getDurationMinutes()));

		if (startsAt.isBefore(Instant.now())) { // RN-05
			throw new BusinessException("Não é possível agendar no passado.");
		}
		if (source == AppointmentSource.PUBLICO) { // RN-07: só horários que a página pública ofereceria
			List<LocalTime> slots = availability.slotsFor(studio, procedure, start.toLocalDate());
			if (!slots.contains(start.toLocalTime())) {
				throw new BusinessException("Este horário não está mais disponível. Escolha outro.");
			}
		}
		if (!blocks.findOverlapping(studioId, startsAt, endsAt).isEmpty()) {
			throw new BusinessException("Este horário está bloqueado na agenda.");
		}
		if (appointments.existsOverlap(studioId, EnumSet.of(AppointmentStatus.PENDENTE, AppointmentStatus.AGENDADO),
				startsAt, endsAt)) { // RN-06 / A-01
			throw new BusinessException("Já existe um atendimento neste intervalo.");
		}

		Appointment a = new Appointment();
		a.setStudioId(studioId);
		a.setProfessionalId(studio.getUser().getId());
		a.setClient(client);
		a.setProcedure(procedure);
		a.setStartsAt(startsAt);
		a.setEndsAt(endsAt);
		a.setSource(source);
		a.setNotes(notes);
		// RN-03: congelamento dos valores vigentes
		a.setPriceCents(procedure.getPriceCents());
		a.setCostCents(procedure.getCostCents());
		a.setDurationMinutes(procedure.getDurationMinutes());
		if (source == AppointmentSource.PAINEL) {
			a.setStatus(AppointmentStatus.AGENDADO);
			a.setConfirmedAt(Instant.now());
		} else {
			a.setStatus(AppointmentStatus.PENDENTE); // RN-08
		}
		return appointments.save(a);
	}

	@Transactional
	public Appointment changeStatus(Long studioId, Long id, AppointmentStatus next, String reason) {
		Appointment a = find(studioId, id);
		if (!a.getStatus().canGoTo(next)) {
			throw new BusinessException(
					"Não é possível mudar de " + a.getStatus().getLabel() + " para " + next.getLabel() + ".");
		}
		if ((next == AppointmentStatus.REALIZADO || next == AppointmentStatus.FALTOU)
				&& a.getStartsAt().isAfter(Instant.now())) {
			throw new BusinessException("O atendimento ainda não aconteceu.");
		}
		a.setStatus(next);
		if (next == AppointmentStatus.AGENDADO) {
			a.setConfirmedAt(Instant.now());
		}
		if (next == AppointmentStatus.CANCELADO) {
			a.setCanceledReason(reason);
		}
		return a;
	}

	@Transactional
	public Appointment setPaid(Long studioId, Long id, boolean paid) {
		Appointment a = find(studioId, id);
		a.setPaid(paid);
		a.setPaidAt(paid ? Instant.now() : null);
		return a;
	}

	@Transactional(readOnly = true)
	public Appointment find(Long studioId, Long id) {
		return appointments.findByIdAndStudioId(id, studioId)
				.orElseThrow(() -> new BusinessException("Atendimento não encontrado."));
	}

	@Transactional(readOnly = true)
	public List<Appointment> forDay(Studio studio, LocalDate day) {
		return forRange(studio, day, day.plusDays(1));
	}

	/** [from, to) no fuso da profissional. */
	@Transactional(readOnly = true)
	public List<Appointment> forRange(Studio studio, LocalDate from, LocalDate to) {
		return appointments.findInRange(studio.getId(), from.atStartOfDay(studio.zone()).toInstant(),
				to.atStartOfDay(studio.zone()).toInstant());
	}

	@Transactional(readOnly = true)
	public List<Appointment> pending(Long studioId) {
		return appointments.findByStudioIdAndStatusOrderByStartsAtAsc(studioId, AppointmentStatus.PENDENTE);
	}

	/** RN-15: agendados que já terminaram há mais de 24h e esperam decisão da profissional. */
	@Transactional(readOnly = true)
	public List<Appointment> unresolved(Long studioId) {
		return appointments.findUnresolvedBefore(studioId, Instant.now().minus(Duration.ofHours(24)));
	}

	@Transactional(readOnly = true)
	public List<Appointment> historyOf(Long studioId, Long clientId) {
		return appointments.findByStudioIdAndClientIdOrderByStartsAtDesc(studioId, clientId);
	}

	/** RN-09: cancela solicitações não respondidas até 2h antes do horário e devolve o slot. */
	@Transactional
	public int expirePending() {
		List<Appointment> expired = appointments.findExpiredPending(Instant.now().plus(Duration.ofHours(2)));
		expired.forEach(a -> {
			a.setStatus(AppointmentStatus.CANCELADO);
			a.setCanceledReason("Solicitação expirada sem resposta");
		});
		return expired.size();
	}
}
