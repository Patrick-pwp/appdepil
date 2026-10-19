package br.com.appdepil.service;

import br.com.appdepil.model.Appointment;
import br.com.appdepil.model.AppointmentSource;
import br.com.appdepil.model.AppointmentStatus;
import br.com.appdepil.model.Client;
import br.com.appdepil.model.Studio;
import br.com.appdepil.repository.AppointmentRepository;
import br.com.appdepil.repository.ClientRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Solicitação feita pela cliente final na página pública, sem login. */
@Service
public class PublicBookingService {

	private static final int MAX_PENDING_PER_PHONE = 3;

	private final ClientRepository clients;
	private final AppointmentRepository appointments;
	private final AppointmentService appointmentService;
	private final RateLimiter limiter;

	public PublicBookingService(ClientRepository clients, AppointmentRepository appointments,
			AppointmentService appointmentService, RateLimiter limiter) {
		this.clients = clients;
		this.appointments = appointments;
		this.appointmentService = appointmentService;
		this.limiter = limiter;
	}

	@Transactional
	public Appointment request(Studio studio, Long procedureId, LocalDate date, LocalTime time, String name,
			String rawPhone, String ip) {
		if (!studio.isActive()) {
			throw new NotFoundException("Página não encontrada.");
		}
		if (!limiter.tryAcquire("pub-ip:" + ip, 10, Duration.ofHours(1))) {
			throw new BusinessException("Muitas tentativas. Tente novamente mais tarde.");
		}
		if (name == null || name.isBlank() || name.length() > 120) {
			throw new BusinessException("Informe seu nome.");
		}
		String phone = PhoneUtil.normalize(rawPhone);
		if (phone == null) {
			throw new BusinessException("Telefone inválido. Use DDD + número.");
		}
		if (appointments.countByStudioIdAndStatusAndClientPhoneE164(studio.getId(), AppointmentStatus.PENDENTE,
				phone) >= MAX_PENDING_PER_PHONE) {
			throw new BusinessException("Você já tem solicitações aguardando confirmação. Aguarde o retorno.");
		}
		// RF-46: reaproveita a cliente se o telefone já existe nesta conta
		Client client = clients.findByStudioIdAndPhoneE164(studio.getId(), phone).orElseGet(() -> {
			Client c = new Client();
			c.setStudioId(studio.getId());
			c.setName(name.trim());
			c.setPhoneE164(phone);
			return clients.save(c);
		});
		return appointmentService.create(studio.getId(), client.getId(), procedureId, date.atTime(time),
				AppointmentSource.PUBLICO, null);
	}
}
