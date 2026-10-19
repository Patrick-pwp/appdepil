package br.com.appdepil.service;

/** Recurso inexistente ou indisponível para quem pediu (vira HTTP 404). */
public class NotFoundException extends BusinessException {
	private static final long serialVersionUID = 1L;

	public NotFoundException(String message) {
		super(message);
	}
}
