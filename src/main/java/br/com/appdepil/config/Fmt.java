package br.com.appdepil.config;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Formatação para os templates: {@code ${@fmt.money(x)}}. Datas são gravadas em UTC e exibidas no fuso da profissional. */
@Component("fmt")
public class Fmt {

	private static final Locale BR = Locale.forLanguageTag("pt-BR");
	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

	public String money(long cents) {
		return NumberFormat.getCurrencyInstance(BR).format(cents / 100.0).replace(' ', ' ');
	}

	public String time(Instant i, ZoneId zone) {
		return i == null ? "" : i.atZone(zone).format(HM);
	}

	public String date(Instant i, ZoneId zone) {
		return i == null ? "" : i.atZone(zone).format(DATE);
	}

	public String dateTime(Instant i, ZoneId zone) {
		return i == null ? "" : date(i, zone) + " " + time(i, zone);
	}

	public String day(LocalDate d) {
		return d.getDayOfWeek().getDisplayName(TextStyle.FULL, BR) + ", " + d.format(DATE);
	}

	public String weekday(int isoDay) {
		return java.time.DayOfWeek.of(isoDay).getDisplayName(TextStyle.FULL, BR);
	}

	public String phone(String e164) {
		if (e164 == null || !e164.startsWith("+55")) {
			return e164 == null ? "" : e164;
		}
		String n = e164.substring(3);
		return n.length() == 11 ? "(" + n.substring(0, 2) + ") " + n.substring(2, 7) + "-" + n.substring(7)
				: n.length() == 10 ? "(" + n.substring(0, 2) + ") " + n.substring(2, 6) + "-" + n.substring(6) : e164;
	}
}
