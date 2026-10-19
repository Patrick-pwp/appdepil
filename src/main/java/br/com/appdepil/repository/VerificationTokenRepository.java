package br.com.appdepil.repository;

import br.com.appdepil.model.VerificationToken;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
	Optional<VerificationToken> findByTokenHashAndType(String tokenHash, VerificationToken.Type type);
	List<VerificationToken> findByUserIdAndTypeAndUsedAtIsNull(Long userId, VerificationToken.Type type);
}
