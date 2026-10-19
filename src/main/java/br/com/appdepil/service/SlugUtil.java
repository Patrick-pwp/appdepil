package br.com.appdepil.service;

import java.text.Normalizer;
import java.util.Set;

public final class SlugUtil {

	/** Caminhos do sistema que não podem virar o endereço público de uma profissional. */
	public static final Set<String> RESERVED = Set.of("painel", "agenda", "clientes", "procedimentos", "config",
			"entrar", "cadastrar", "sair", "financeiro", "assinatura", "precos", "blog", "admin", "api", "css",
			"js", "webjars", "error", "h2-console", "senha", "static", "favicon.ico");

	private SlugUtil() {
	}

	public static String from(String text) {
		if (text == null) {
			return "";
		}
		String s = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase()
				.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-+|-+$)", "");
		return s.length() > 60 ? s.substring(0, 60) : s;
	}

	public static boolean isValid(String slug) {
		return slug != null && slug.matches("[a-z0-9]+(-[a-z0-9]+)*") && slug.length() >= 3 && slug.length() <= 60
				&& !RESERVED.contains(slug);
	}
}
