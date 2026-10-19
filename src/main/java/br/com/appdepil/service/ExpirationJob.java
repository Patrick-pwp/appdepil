package br.com.appdepil.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpirationJob {

	private final AppointmentService appointments;

	public ExpirationJob(AppointmentService appointments) {
		this.appointments = appointments;
	}

	@Scheduled(fixedDelay = 10 * 60 * 1000L, initialDelay = 60 * 1000L)
	public void expirePending() {
		appointments.expirePending();
	}
}
