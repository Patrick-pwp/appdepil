package br.com.appdepil.controller;

import br.com.appdepil.model.Appointment;
import br.com.appdepil.model.AppointmentStatus;
import br.com.appdepil.model.Studio;
import br.com.appdepil.security.AppUserDetails;
import br.com.appdepil.service.AppointmentService;
import br.com.appdepil.service.StudioService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

	private final AppointmentService appointments;
	private final StudioService studios;

	public DashboardController(AppointmentService appointments, StudioService studios) {
		this.appointments = appointments;
		this.studios = studios;
	}

	/** Tela "Hoje": atendimentos do dia, solicitações pendentes e pendências. */
	@GetMapping("/painel")
	public String today(@AuthenticationPrincipal AppUserDetails me, Model model) {
		Long studioId = me.getStudioId();
		Studio studio = studios.get(studioId);
		LocalDate today = LocalDate.now(studio.zone());
		List<Appointment> day = appointments.forDay(studio, today).stream()
				.filter(a -> a.getStatus() != AppointmentStatus.CANCELADO).toList();
		model.addAttribute("hoje", today);
		model.addAttribute("atendimentos", day);
		model.addAttribute("pendentes", appointments.pending(studioId));
		model.addAttribute("porResolver", appointments.unresolved(studioId));
		return "painel";
	}
}
