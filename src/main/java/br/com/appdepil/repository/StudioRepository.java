package br.com.appdepil.repository;

import br.com.appdepil.model.Studio;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudioRepository extends JpaRepository<Studio, Long> {

	Optional<Studio> findBySlugAndDeletedAtIsNull(String slug);

	Optional<Studio> findByUserIdAndDeletedAtIsNull(Long userId);

	boolean existsBySlug(String slug);

	/** Trava a linha do studio: serializa a criação de atendimentos da conta (RN-06 / A-04). */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select s from Studio s where s.id = :id")
	Optional<Studio> lockById(@Param("id") Long id);
}
