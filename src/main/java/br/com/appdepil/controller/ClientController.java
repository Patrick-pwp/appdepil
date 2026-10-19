package br.com.appdepil.controller;

import br.com.appdepil.form.ClientForm;
import br.com.appdepil.model.Appointment;
import br.com.appdepil.model.AppointmentStatus;
import br.com.appdepil.security.AppUserDetails;
import br.com.appdepil.service.AppointmentService;
import br.com.appdepil.service.BusinessException;
import br.com.appdepil.service.ClientService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
public class ClientController {

	private final ClientService clients;
	private final AppointmentService appointments;

	public ClientController(ClientService clients, AppointmentService appointments) {
		this.clients = clients;
		this.appointments = appointments;
	}

	@GetMapping
	public String list(@AuthenticationPrincipal AppUserDetails me, @RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int pagina, Model model) {
		model.addAttribute("pagina", clients.search(me.getStudioId(), q, pagina));
		model.addAttribute("q", q);
		return "clientes";
	}

	@GetMapping("/novo")
	public String newForm(Model model) {
		model.addAttribute("form", new ClientForm());
		return "clienteForm";
	}

	@GetMapping("/{id}/editar")
	public String edit(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id, Model model) {
		model.addAttribute("form", clients.toForm(clients.get(me.getStudioId(), id)));
		return "clienteForm";
	}

	@PostMapping("/salvar")
	public String save(@AuthenticationPrincipal AppUserDetails me, @Valid ClientForm form, BindingResult result,
			Model model, RedirectAttributes attributes) {
		model.addAttribute("form", form);
		if (result.hasErrors()) {
			return "clienteForm";
		}
		try {
			var saved = clients.save(me.getStudioId(), form);
			attributes.addFlashAttribute("mensagem", "Cliente salva.");
			return "redirect:/clientes/" + saved.getId();
		} catch (BusinessException e) {
			model.addAttribute("erro", e.getMessage());
			return "clienteForm";
		}
	}

	/** RF-12: ficha com histórico, total gasto e último atendimento. */
	@GetMapping("/{id}")
	public String detail(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id, Model model) {
		var client = clients.get(me.getStudioId(), id);
		List<Appointment> history = appointments.historyOf(me.getStudioId(), id);
		long spent = history.stream().filter(a -> a.getStatus() == AppointmentStatus.REALIZADO)
				.mapToLong(Appointment::getPriceCents).sum();
		Instant last = history.stream().filter(a -> a.getStatus() == AppointmentStatus.REALIZADO)
				.map(Appointment::getStartsAt).findFirst().orElse(null);
		model.addAttribute("c", client);
		model.addAttribute("historico", history);
		model.addAttribute("totalGasto", spent);
		model.addAttribute("ultimo", last);
		return "clienteFicha";
	}
}
