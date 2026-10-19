package br.com.appdepil.controller;

import br.com.appdepil.form.AppointmentForm;
import br.com.appdepil.model.Appointment;
import br.com.appdepil.model.AppointmentSource;
import br.com.appdepil.model.AppointmentStatus;
import br.com.appdepil.model.Studio;
import br.com.appdepil.security.AppUserDetails;
import br.com.appdepil.service.AppointmentService;
import br.com.appdepil.service.BusinessException;
import br.com.appdepil.service.ClientService;
import br.com.appdepil.service.ProcedureService;
import br.com.appdepil.service.StudioService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@org.springframework.web.bind.annotation.RequestMapping("/agenda")
public class AgendaController {

	private final AppointmentService appointments;
	private final StudioService studios;
	private final ClientService clients;
	private final ProcedureService procedures;

	public AgendaController(AppointmentService appointments, StudioService studios, ClientService clients,
			ProcedureService procedures) {
		this.appointments = appointments;
		this.studios = studios;
		this.clients = clients;
		this.procedures = procedures;
	}

	/** RF-31: visão diária (padrão) ou semanal. */
	@GetMapping
	public String agenda(@AuthenticationPrincipal AppUserDetails me,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate data,
			@RequestParam(defaultValue = "dia") String visao, Model model) {
		Studio studio = studios.get(me.getStudioId());
		LocalDate day = data != null ? data : LocalDate.now(studio.zone());
		boolean week = "semana".equals(visao);
		LocalDate from = week ? day.minusDays(day.getDayOfWeek().getValue() - 1L) : day;
		LocalDate to = week ? from.plusDays(7) : day.plusDays(1);
		List<Appointment> list = appointments.forRange(studio, from, to);
		model.addAttribute("lista", list);
		model.addAttribute("data", day);
		model.addAttribute("de", from);
		model.addAttribute("ate", to.minusDays(1));
		model.addAttribute("visao", week ? "semana" : "dia");
		model.addAttribute("anterior", week ? day.minusWeeks(1) : day.minusDays(1));
		model.addAttribute("proximo", week ? day.plusWeeks(1) : day.plusDays(1));
		return "agenda";
	}

	@GetMapping("/novo")
	public String newForm(@AuthenticationPrincipal AppUserDetails me,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate data,
			@RequestParam(required = false) Long clienteId, Model model) {
		AppointmentForm form = new AppointmentForm();
		form.setDate(data != null ? data : LocalDate.now(studios.get(me.getStudioId()).zone()));
		form.setClientId(clienteId);
		return formView(me, form, model);
	}

	@PostMapping("/novo")
	public String create(@AuthenticationPrincipal AppUserDetails me, @Valid AppointmentForm form,
			BindingResult result, Model model, RedirectAttributes attributes) {
		if (result.hasErrors()) {
			return formView(me, form, model);
		}
		try {
			Appointment a = appointments.create(me.getStudioId(), form.getClientId(), form.getProcedureId(),
					form.getDate().atTime(form.getTime()), AppointmentSource.PAINEL, form.getNotes());
			attributes.addFlashAttribute("mensagem", "Atendimento agendado.");
			return "redirect:/agenda?data=" + a.getStartsAt().atZone(studios.get(me.getStudioId()).zone()).toLocalDate();
		} catch (BusinessException e) {
			model.addAttribute("erro", e.getMessage());
			return formView(me, form, model);
		}
	}

	private String formView(AppUserDetails me, AppointmentForm form, Model model) {
		model.addAttribute("form", form);
		model.addAttribute("clientes", clients.search(me.getStudioId(), null, 0).getContent());
		model.addAttribute("procedimentos", procedures.listActive(me.getStudioId()));
		return "agendaNovo";
	}

	@GetMapping("/solicitacoes")
	public String requests(@AuthenticationPrincipal AppUserDetails me, Model model) {
		model.addAttribute("pendentes", appointments.pending(me.getStudioId()));
		return "solicitacoes";
	}

	@GetMapping("/pendencias")
	public String unresolved(@AuthenticationPrincipal AppUserDetails me, Model model) {
		model.addAttribute("porResolver", appointments.unresolved(me.getStudioId()));
		return "pendencias";
	}

	@GetMapping("/{id}")
	public String detail(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id, Model model) {
		model.addAttribute("a", appointments.find(me.getStudioId(), id));
		return "atendimento";
	}

	@PostMapping("/{id}/status")
	public String status(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id,
			@RequestParam AppointmentStatus novo, @RequestParam(required = false) String motivo,
			@RequestParam(required = false, defaultValue = "/agenda/") String voltar,
			RedirectAttributes attributes) {
		try {
			appointments.changeStatus(me.getStudioId(), id, novo, motivo);
			attributes.addFlashAttribute("mensagem", "Atendimento: " + novo.getLabel() + ".");
		} catch (BusinessException e) {
			attributes.addFlashAttribute("erro", e.getMessage());
		}
		return "redirect:" + safeBack(voltar, id);
	}

	@PostMapping("/{id}/pago")
	public String paid(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id,
			@RequestParam boolean pago, RedirectAttributes attributes) {
		appointments.setPaid(me.getStudioId(), id, pago);
		attributes.addFlashAttribute("mensagem", pago ? "Marcado como pago." : "Marcado como não pago.");
		return "redirect:/agenda/" + id;
	}

	/** Só aceita retornos internos do painel (evita redirecionamento aberto). */
	private static String safeBack(String voltar, Long id) {
		if (voltar != null && voltar.startsWith("/") && !voltar.startsWith("//") && !voltar.contains("\\")
				&& !voltar.contains("\r") && !voltar.contains("\n")) {
			return voltar.equals("/agenda/") ? "/agenda/" + id : voltar;
		}
		return "/agenda/" + id;
	}
}
