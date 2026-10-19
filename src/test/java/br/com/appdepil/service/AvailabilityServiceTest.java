package br.com.appdepil.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.appdepil.model.BusinessHour;
import br.com.appdepil.service.AvailabilityService.Interval;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;

class AvailabilityServiceTest {

	private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");
	private static final LocalDate DAY = LocalDate.of(2030, 3, 4); // segunda-feira, futuro
	private static final Instant LONG_BEFORE = Instant.parse("2030-01-01T00:00:00Z");

	private static BusinessHour hour(String opens, String closes, String breakStart, String breakEnd) {
		BusinessHour h = new BusinessHour();
		h.setWeekday(1);
		h.setOpensAt(LocalTime.parse(opens));
		h.setClosesAt(LocalTime.parse(closes));
		if (breakStart != null) {
			h.setBreakStart(LocalTime.parse(breakStart));
			h.setBreakEnd(LocalTime.parse(breakEnd));
		}
		return h;
	}

	private static Interval busy(String from, String to) {
		return new Interval(DAY.atTime(LocalTime.parse(from)).atZone(SP).toInstant(),
				DAY.atTime(LocalTime.parse(to)).atZone(SP).toInstant());
	}

	private static List<LocalTime> slots(BusinessHour h, int duration, List<Interval> busy, Instant now, int advance) {
		return AvailabilityService.computeSlots(h, DAY, duration, busy, now, advance, SP, 30);
	}

	@Test
	void ofereceTodosOsHorariosQueCabemNoExpediente() {
		var result = slots(hour("09:00", "11:00", null, null), 60, List.of(), LONG_BEFORE, 0);
		assertThat(result).containsExactly(LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0));
	}

	@Test
	void diaFechadoOuSemHorarioNaoTemSlots() {
		BusinessHour closed = hour("09:00", "18:00", null, null);
		closed.setClosed(true);
		assertThat(slots(closed, 30, List.of(), LONG_BEFORE, 0)).isEmpty();
		assertThat(slots(null, 30, List.of(), LONG_BEFORE, 0)).isEmpty();
	}

	@Test
	void naoOfereceHorarioQueInvadeOAlmoco() {
		var result = slots(hour("11:00", "14:00", "12:00", "13:00"), 60, List.of(), LONG_BEFORE, 0);
		// 11:00 termina às 12:00 (ok); 11:30 invadiria o almoço; 12:00 e 12:30 também; 13:00 em diante ok
		assertThat(result).containsExactly(LocalTime.of(11, 0), LocalTime.of(13, 0));
	}

	/** A-01: atendimento de 60 min às 10:00 bloqueia 10:30; a igualdade exata de horário não bastaria. */
	@Test
	void conflitoEhPorIntersecaoDeIntervalosEnaoPorIgualdade() {
		var result = slots(hour("09:00", "12:00", null, null), 60, List.of(busy("10:00", "11:00")), LONG_BEFORE, 0);
		assertThat(result).containsExactly(LocalTime.of(9, 0), LocalTime.of(11, 0));
		assertThat(result).doesNotContain(LocalTime.of(9, 30), LocalTime.of(10, 0), LocalTime.of(10, 30));
	}

	@Test
	void atendimentoEncostadoNoFimDeOutroNaoConflita() {
		var result = slots(hour("09:00", "11:00", null, null), 60, List.of(busy("09:00", "10:00")), LONG_BEFORE, 0);
		assertThat(result).containsExactly(LocalTime.of(10, 0));
	}

	@Test
	void bloqueioRemoveOsHorariosDoPeriodo() {
		var result = slots(hour("09:00", "12:00", null, null), 30, List.of(busy("09:00", "11:00")), LONG_BEFORE, 0);
		assertThat(result).containsExactly(LocalTime.of(11, 0), LocalTime.of(11, 30));
	}

	@Test
	void respeitaAntecedenciaMinima() {
		// "agora" = 09:00 local; antecedência de 2h => primeiro horário possível é 11:00
		Instant now = DAY.atTime(9, 0).atZone(SP).toInstant();
		var result = slots(hour("09:00", "12:00", null, null), 30, List.of(), now, 2);
		assertThat(result).containsExactly(LocalTime.of(11, 0), LocalTime.of(11, 30));
	}

	@Test
	void procedimentoMaisLongoQueOExpedienteNaoGeraSlots() {
		assertThat(slots(hour("09:00", "10:00", null, null), 90, List.of(), LONG_BEFORE, 0)).isEmpty();
	}
}
