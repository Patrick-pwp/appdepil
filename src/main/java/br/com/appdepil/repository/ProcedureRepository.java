package br.com.appdepil.repository;

import br.com.appdepil.model.Procedure;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcedureRepository extends JpaRepository<Procedure, Long> {
	List<Procedure> findByStudioIdOrderByNameAsc(Long studioId);
	List<Procedure> findByStudioIdAndActiveTrueOrderByNameAsc(Long studioId);
	List<Procedure> findByStudioIdAndActiveTrueAndPublicVisibleTrueOrderByNameAsc(Long studioId);
	Optional<Procedure> findByIdAndStudioId(Long id, Long studioId);
}
