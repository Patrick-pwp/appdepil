package br.com.appdepil.support;

import br.com.appdepil.service.EmailSender;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Guarda o último e-mail enviado a cada destinatário, para os testes extraírem o token do link. */
public class RecordingEmailSender implements EmailSender {

	private static final Pattern TOKEN = Pattern.compile("/verificar/([A-Za-z0-9_-]+)");
	private final Map<String, String> lastBody = new ConcurrentHashMap<>();

	@Override
	public void send(String to, String subject, String body) {
		lastBody.put(to, body);
	}

	public String lastVerificationToken(String to) {
		Matcher m = TOKEN.matcher(lastBody.getOrDefault(to, ""));
		return m.find() ? m.group(1) : null;
	}

	@TestConfiguration
	public static class Config {
		@Bean
		@Primary
		RecordingEmailSender recordingEmailSender() {
			return new RecordingEmailSender();
		}
	}
}
