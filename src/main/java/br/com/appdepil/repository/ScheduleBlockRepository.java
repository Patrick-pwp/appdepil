package br.com.appdepil.repository;

import br.com.appdepil.model.ScheduleBlock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScheduleBlockRepository extends JpaRepository<ScheduleBlock, Long> {

	Optional<ScheduleBlock> findByIdAndStudioId(Long id, Long studioId);

	List<ScheduleBlock> findByStudioIdAndEndsAtAfterOrderByStartsAtAsc(Long studioId, Instant after);

	@Query("select b from ScheduleBlock b where b.studioId = :studioId and b.startsAt < :end and b.endsAt > :start")
	List<ScheduleBlock> findOverlapping(@Param("studioId") Long studioId, @Param("start") Instant start,
			@Param("end") Instant end);
}
