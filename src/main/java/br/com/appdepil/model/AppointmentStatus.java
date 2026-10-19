package br.com.appdepil.model;

import java.util.EnumSet;
import java.util.Set;

/** Ciclo do atendimento (seção 08 do levantamento). "Pago" é um campo à parte, não um estado. */
public enum AppointmentStatus {
	PENDENTE("Pendente"), AGENDADO("Agendado"), REALIZADO("Realizado"), FALTOU("Faltou"), CANCELADO("Cancelado");

	private final String label;

	AppointmentStatus(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

	/** Estados que ocupam horário na agenda (RN-06). */
	public boolean isActive() {
		return this == PENDENTE || this == AGENDADO;
	}

	public Set<AppointmentStatus> allowedNext() {
		switch (this) {
		case PENDENTE:
			return EnumSet.of(AGENDADO, CANCELADO);
		case AGENDADO:
			return EnumSet.of(REALIZADO, FALTOU, CANCELADO);
		default:
			return EnumSet.noneOf(AppointmentStatus.class);
		}
	}

	public boolean canGoTo(AppointmentStatus next) {
		return allowedNext().contains(next);
	}
}
