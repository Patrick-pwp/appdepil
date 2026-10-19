package br.com.appdepil.service;

import br.com.appdepil.model.Studio;
import br.com.appdepil.model.StudioStatus;
import br.com.appdepil.model.User;
import br.com.appdepil.model.VerificationToken;
import br.com.appdepil.repository.StudioRepository;
import br.com.appdepil.repository.UserRepository;
import br.com.appdepil.repository.VerificationTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** RF-04: a profissional confirma o e-mail antes de o link público ser liberado. */
@Service
public class VerificationService {

	static final Duration VERIFICATION_TTL = Duration.ofHours(24);
	private static final SecureRandom RANDOM = new SecureRandom();

	private final VerificationTokenRepository tokens;
	private final UserRepository users;
	private final StudioRepository studios;
	private final EmailSender email;
	private final String baseUrl;

	public VerificationService(VerificationTokenRepository tokens, UserRepository users, StudioRepository studios,
			EmailSender email, @Value("${appdepil.base-url}") String baseUrl) {
		this.tokens = tokens;
		this.users = users;
		this.studios = studios;
		this.email = email;
		this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
	}

	/** Gera um token novo (invalidando os anteriores ainda não usados) e envia o e-mail com o link. */
	@Transactional
	public void sendVerification(User user) {
		tokens.findByUserIdAndTypeAndUsedAtIsNull(user.getId(), VerificationToken.Type.VERIFICACAO)
				.forEach(t -> t.setUsedAt(Instant.now()));
		byte[] raw = new byte[32];
		RANDOM.nextBytes(raw);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);

		VerificationToken t = new VerificationToken();
		t.setUserId(user.getId());
		t.setType(VerificationToken.Type.VERIFICACAO);
		t.setTokenHash(hash(token));
		t.setExpiresAt(Instant.now().plus(VERIFICATION_TTL));
		tokens.save(t);

		email.send(user.getEmail(), "Confirme seu e-mail no AppDepil",
				"Olá, " + user.getName() + "!\n\nConfirme seu e-mail para liberar sua página de agendamento:\n"
						+ baseUrl + "/verificar/" + token + "\n\nO link vale por 24 horas.");
	}

	@Transactional
	public void resend(Long userId) {
		User user = users.findById(userId).orElseThrow(() -> new NotFoundException("Usuária não encontrada."));
		if (user.getEmailVerifiedAt() != null) {
			throw new BusinessException("Seu e-mail já foi confirmado.");
		}
		sendVerification(user);
	}

	/** Consome o token: marca o e-mail como verificado e ativa o studio. */
	@Transactional
	public void verify(String token) {
		VerificationToken t = tokens.findByTokenHashAndType(hash(token == null ? "" : token),
				VerificationToken.Type.VERIFICACAO).filter(x -> x.isUsable(Instant.now()))
				.orElseThrow(() -> new BusinessException("Link inválido ou expirado. Peça um novo no painel."));
		t.setUsedAt(Instant.now());
		User user = users.findById(t.getUserId()).orElseThrow(() -> new BusinessException("Link inválido."));
		user.setEmailVerifiedAt(Instant.now());
		Studio studio = studios.findByUserIdAndDeletedAtIsNull(user.getId()).orElse(null);
		if (studio != null && studio.getStatus() == StudioStatus.AGUARDANDO_VERIFICACAO) {
			studio.setStatus(StudioStatus.ATIVO);
		}
	}

	static String hash(String token) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
