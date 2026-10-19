package br.com.appdepil.service;

/** Erro de regra de negócio com mensagem pronta para exibir ao usuário. */
public class BusinessException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public BusinessException(String message) {
		super(message);
	}
}
