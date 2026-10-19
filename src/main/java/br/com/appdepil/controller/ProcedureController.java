package br.com.appdepil.controller;

import br.com.appdepil.form.ProcedureForm;
import br.com.appdepil.security.AppUserDetails;
import br.com.appdepil.service.ProcedureService;
import jakarta.validation.Valid;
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
@RequestMapping("/procedimentos")
public class ProcedureController {

	private final ProcedureService procedures;

	public ProcedureController(ProcedureService procedures) {
		this.procedures = procedures;
	}

	@GetMapping
	public String list(@AuthenticationPrincipal AppUserDetails me, Model model) {
		model.addAttribute("procedimentos", procedures.list(me.getStudioId()));
		return "procedimentos";
	}

	@GetMapping("/novo")
	public String newForm(Model model) {
		model.addAttribute("form", new ProcedureForm());
		return "procedimentoForm";
	}

	@GetMapping("/{id}/editar")
	public String edit(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id, Model model) {
		model.addAttribute("form", procedures.toForm(procedures.get(me.getStudioId(), id)));
		return "procedimentoForm";
	}

	@PostMapping("/salvar")
	public String save(@AuthenticationPrincipal AppUserDetails me, @Valid ProcedureForm form, BindingResult result,
			Model model, RedirectAttributes attributes) {
		if (result.hasErrors()) {
			model.addAttribute("form", form);
			return "procedimentoForm";
		}
		procedures.save(me.getStudioId(), form);
		attributes.addFlashAttribute("mensagem", "Procedimento salvo.");
		return "redirect:/procedimentos";
	}

	@PostMapping("/{id}/ativo")
	public String toggle(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id,
			@RequestParam boolean ativo, RedirectAttributes attributes) {
		procedures.setActive(me.getStudioId(), id, ativo);
		attributes.addFlashAttribute("mensagem", ativo ? "Procedimento ativado." : "Procedimento inativado.");
		return "redirect:/procedimentos";
	}
}
