package br.com.appdepil.service;

/** RN-13: telefone normalizado em E.164 (assume Brasil quando vier sem código do país). */
public final class PhoneUtil {

	private PhoneUtil() {
	}

	/** @return telefone em E.164 (+55DDNNNNNNNNN) ou null se inválido. */
	public static String normalize(String raw) {
		if (raw == null) {
			return null;
		}
		String digits = raw.replaceAll("\\D", "");
		if (digits.startsWith("55") && (digits.length() == 12 || digits.length() == 13)) {
			return "+" + digits;
		}
		if (digits.length() == 10 || digits.length() == 11) {
			return "+55" + digits;
		}
		return null;
	}
}
