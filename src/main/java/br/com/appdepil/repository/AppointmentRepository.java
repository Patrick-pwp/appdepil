package br.com.appdepil.repository;

import br.com.appdepil.model.Appointment;
import br.com.appdepil.model.AppointmentStatus;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	Optional<Appointment> findByIdAndStudioId(Long id, Long studioId);

	/** Interseção de intervalos (RN-06 / A-01): inicio < fim existente E fim > início existente. */
	@Query("""
			select count(a) > 0 from Appointment a
			where a.studioId = :studioId and a.status in :statuses
			  and a.startsAt < :end and a.endsAt > :start
			""")
	boolean existsOverlap(@Param("studioId") Long studioId, @Param("statuses") Collection<AppointmentStatus> statuses,
			@Param("start") Instant start, @Param("end") Instant end);

	@Query("""
			select a from Appointment a
			where a.studioId = :studioId and a.startsAt < :end and a.endsAt > :start
			order by a.startsAt
			""")
	List<Appointment> findInRange(@Param("studioId") Long studioId, @Param("start") Instant start,
			@Param("end") Instant end);

	@Query("""
			select a from Appointment a
			where a.studioId = :studioId and a.status in :statuses and a.startsAt < :end and a.endsAt > :start
			order by a.startsAt
			""")
	List<Appointment> findActiveInRange(@Param("studioId") Long studioId,
			@Param("statuses") Collection<AppointmentStatus> statuses, @Param("start") Instant start,
			@Param("end") Instant end);

	List<Appointment> findByStudioIdAndStatusOrderByStartsAtAsc(Long studioId, AppointmentStatus status);

	List<Appointment> findByStudioIdAndClientIdOrderByStartsAtDesc(Long studioId, Long clientId);

	long countByStudioIdAndStatusAndClientPhoneE164(Long studioId, AppointmentStatus status, String phone);

	@Query("""
			select a from Appointment a
			where a.studioId = :studioId and a.status = 'AGENDADO' and a.endsAt < :limit
			order by a.startsAt
			""")
	List<Appointment> findUnresolvedBefore(@Param("studioId") Long studioId, @Param("limit") Instant limit);

	/** RN-09: pendentes cujo horário está a menos de 2h (ou já passou) sem resposta. */
	@Query("select a from Appointment a where a.status = 'PENDENTE' and a.startsAt < :limit")
	List<Appointment> findExpiredPending(@Param("limit") Instant limit);
}
