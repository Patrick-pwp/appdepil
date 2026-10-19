package br.com.appdepil.service;

import br.com.appdepil.model.AppointmentStatus;
import br.com.appdepil.model.BusinessHour;
import br.com.appdepil.model.Procedure;
import br.com.appdepil.model.Studio;
import br.com.appdepil.repository.AppointmentRepository;
import br.com.appdepil.repository.BusinessHourRepository;
import br.com.appdepil.repository.ScheduleBlockRepository;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cálculo de horários livres (RN-06 e RN-07). */
@Service
public class AvailabilityService {

	public static final int STEP_MINUTES = 15;

	/** Intervalo ocupado [start, end). */
	public record Interval(Instant start, Instant end) {
		boolean overlaps(Instant s, Instant e) {
			return s.isBefore(end) && e.isAfter(start);
		}
	}

	private final BusinessHourRepository hours;
	private final AppointmentRepository appointments;
	private final ScheduleBlockRepository blocks;

	public AvailabilityService(BusinessHourRepository hours, AppointmentRepository appointments,
			ScheduleBlockRepository blocks) {
		this.hours = hours;
		this.appointments = appointments;
		this.blocks = blocks;
	}

	@Transactional(readOnly = true)
	public List<LocalTime> slotsFor(Studio studio, Procedure procedure, LocalDate date) {
		ZoneId zone = studio.zone();
		Instant dayStart = date.atStartOfDay(zone).toInstant();
		Instant dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant();
		BusinessHour hour = hours.findByStudioIdAndWeekday(studio.getId(), date.getDayOfWeek().getValue()).orElse(null);
		List<Interval> busy = new ArrayList<>();
		appointments.findActiveInRange(studio.getId(), EnumSet.of(AppointmentStatus.PENDENTE, AppointmentStatus.AGENDADO),
				dayStart, dayEnd).forEach(a -> busy.add(new Interval(a.getStartsAt(), a.getEndsAt())));
		blocks.findOverlapping(studio.getId(), dayStart, dayEnd)
				.forEach(b -> busy.add(new Interval(b.getStartsAt(), b.getEndsAt())));
		return computeSlots(hour, date, procedure.getDurationMinutes(), busy, Instant.now(), studio.getMinAdvanceHours(),
				zone, STEP_MINUTES);
	}

	/**
	 * Função pura, sem acesso a banco, para ser testada à exaustão.
	 *
	 * @return inícios possíveis para um atendimento de {@code durationMinutes} no dia.
	 */
	public static List<LocalTime> computeSlots(BusinessHour hour, LocalDate date, int durationMinutes,
			List<Interval> busy, Instant now, int minAdvanceHours, ZoneId zone, int stepMinutes) {
		List<LocalTime> result = new ArrayList<>();
		if (hour == null || hour.isClosed() || hour.getOpensAt() == null || hour.getClosesAt() == null
				|| durationMinutes <= 0) {
			return result;
		}
		Instant earliest = now.plus(Duration.ofHours(minAdvanceHours));
		LocalDateTime closes = date.atTime(hour.getClosesAt());
		for (LocalDateTime start = date.atTime(hour.getOpensAt()); !start.plusMinutes(durationMinutes)
				.isAfter(closes); start = start.plusMinutes(stepMinutes)) {
			LocalDateTime end = start.plusMinutes(durationMinutes);
			if (hour.getBreakStart() != null && hour.getBreakEnd() != null
					&& start.isBefore(date.atTime(hour.getBreakEnd())) && end.isAfter(date.atTime(hour.getBreakStart()))) {
				continue;
			}
			Instant s = start.atZone(zone).toInstant();
			Instant e = end.atZone(zone).toInstant();
			if (s.isBefore(earliest)) {
				continue;
			}
			if (busy.stream().anyMatch(i -> i.overlaps(s, e))) {
				continue;
			}
			result.add(start.toLocalTime());
		}
		return result;
	}
}
