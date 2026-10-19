package br.com.appdepil.service;

/** Envio de e-mail transacional. Implementações: log (padrão/dev) e SMTP. */
public interface EmailSender {
	void send(String to, String subject, String body);
}
