package br.com.appdepil.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Escreve o e-mail no log. Útil em desenvolvimento: o link de verificação aparece no console. */
@Component
@ConditionalOnProperty(name = "appdepil.mail.mode", havingValue = "log", matchIfMissing = true)
public class LogEmailSender implements EmailSender {

	private static final Logger log = LoggerFactory.getLogger(LogEmailSender.class);

	@Override
	public void send(String to, String subject, String body) {
		log.info("E-MAIL (modo log) para={} assunto={}\n{}", to, subject, body);
	}
}
