package br.com.appdepil.controller;

import br.com.appdepil.model.Procedure;
import br.com.appdepil.model.Studio;
import br.com.appdepil.service.AvailabilityService;
import br.com.appdepil.service.BusinessException;
import br.com.appdepil.service.ProcedureService;
import br.com.appdepil.service.PublicBookingService;
import br.com.appdepil.service.StudioService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Página pública de agendamento: appdepil.com.br/{slug}. Sem login. */
@Controller
public class PublicController {

	private final StudioService studios;
	private final ProcedureService procedures;
	private final AvailabilityService availability;
	private final PublicBookingService booking;

	public PublicController(StudioService studios, ProcedureService procedures, AvailabilityService availability,
			PublicBookingService booking) {
		this.studios = studios;
		this.procedures = procedures;
		this.availability = availability;
		this.booking = booking;
	}

	@GetMapping("/{slug}")
	public String page(@PathVariable String slug,
			@RequestParam(required = false) Long procedimento,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate data, Model model) {
		Studio studio = studios.getBySlug(slug);
		return render(studio, procedimento, data, model);
	}

	private String render(Studio studio, Long procedureId, LocalDate date, Model model) {
		model.addAttribute("pub", studio);
		List<Procedure> list = procedures.listPublic(studio.getId());
		model.addAttribute("procedimentos", list);
		LocalDate day = date != null ? date : LocalDate.now(studio.zone());
		model.addAttribute("data", day);
		Procedure selected = list.stream().filter(p -> p.getId().equals(procedureId)).findFirst().orElse(null);
		model.addAttribute("selecionado", selected);
		model.addAttribute("horarios", selected == null || day.isBefore(LocalDate.now(studio.zone())) ? List.of()
				: availability.slotsFor(studio, selected, day));
		return "publico";
	}

	@PostMapping("/{slug}/solicitar")
	public String request(@PathVariable String slug, @RequestParam Long procedimento,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate data,
			@RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime hora, @RequestParam String nome,
			@RequestParam String telefone, HttpServletRequest http, Model model, RedirectAttributes attributes) {
		Studio studio = studios.getBySlug(slug);
		try {
			var a = booking.request(studio, procedimento, data, hora, nome, telefone, http.getRemoteAddr());
			attributes.addFlashAttribute("resumo", a.getProcedure().getName());
			attributes.addFlashAttribute("quando", data + " " + hora);
			return "redirect:/" + slug + "/confirmacao";
		} catch (BusinessException e) {
			model.addAttribute("erro", e.getMessage());
			return render(studio, procedimento, data, model);
		}
	}

	@GetMapping("/{slug}/confirmacao")
	public String confirmation(@PathVariable String slug, Model model) {
		model.addAttribute("pub", studios.getBySlug(slug));
		return "publicoConfirmacao";
	}
}
