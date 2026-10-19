package br.com.appdepil.repository;

import br.com.appdepil.model.Client;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientRepository extends JpaRepository<Client, Long> {

	Optional<Client> findByIdAndStudioId(Long id, Long studioId);

	Optional<Client> findByStudioIdAndPhoneE164(Long studioId, String phoneE164);

	List<Client> findByStudioIdAndActiveTrueOrderByNameAsc(Long studioId);

	@Query("""
			select c from Client c
			where c.studioId = :studioId
			  and (:q is null or lower(c.name) like lower(concat('%', :q, '%')) or c.phoneE164 like concat('%', :digits, '%'))
			order by c.name
			""")
	Page<Client> search(@Param("studioId") Long studioId, @Param("q") String q, @Param("digits") String digits,
			Pageable pageable);
}
