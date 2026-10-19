package br.com.appdepil.repository;

import br.com.appdepil.model.BusinessHour;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessHourRepository extends JpaRepository<BusinessHour, Long> {
	List<BusinessHour> findByStudioIdOrderByWeekdayAsc(Long studioId);
	Optional<BusinessHour> findByStudioIdAndWeekday(Long studioId, int weekday);
}
