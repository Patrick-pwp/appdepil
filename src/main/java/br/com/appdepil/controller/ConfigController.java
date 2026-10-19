package br.com.appdepil.controller;

import br.com.appdepil.form.BlockForm;
import br.com.appdepil.form.HoursForm;
import br.com.appdepil.form.StudioForm;
import br.com.appdepil.security.AppUserDetails;
import br.com.appdepil.service.BusinessException;
import br.com.appdepil.service.StudioService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/config")
public class ConfigController {

	private final StudioService studios;

	public ConfigController(StudioService studios) {
		this.studios = studios;
	}

	@GetMapping("/perfil")
	public String profile(@AuthenticationPrincipal AppUserDetails me, Model model) {
		model.addAttribute("form", studios.toForm(studios.get(me.getStudioId())));
		return "configPerfil";
	}

	@PostMapping("/perfil")
	public String saveProfile(@AuthenticationPrincipal AppUserDetails me, @Valid StudioForm form,
			BindingResult result, Model model, RedirectAttributes attributes) {
		model.addAttribute("form", form);
		if (result.hasErrors()) {
			return "configPerfil";
		}
		try {
			studios.updateProfile(me.getStudioId(), form);
		} catch (BusinessException e) {
			model.addAttribute("erro", e.getMessage());
			return "configPerfil";
		}
		attributes.addFlashAttribute("mensagem", "Perfil atualizado.");
		return "redirect:/config/perfil";
	}

	@GetMapping("/horarios")
	public String hours(@AuthenticationPrincipal AppUserDetails me, Model model) {
		return hoursView(me, studios.hoursForm(me.getStudioId()), new BlockForm(), model);
	}

	@PostMapping("/horarios")
	public String saveHours(@AuthenticationPrincipal AppUserDetails me, HoursForm form, Model model,
			RedirectAttributes attributes) {
		try {
			studios.saveHours(me.getStudioId(), form);
		} catch (BusinessException e) {
			model.addAttribute("erro", e.getMessage());
			return hoursView(me, form, new BlockForm(), model);
		}
		attributes.addFlashAttribute("mensagem", "Horários atualizados.");
		return "redirect:/config/horarios";
	}

	@PostMapping("/bloqueios")
	public String addBlock(@AuthenticationPrincipal AppUserDetails me, @Valid BlockForm block,
			BindingResult result, Model model, RedirectAttributes attributes) {
		if (result.hasErrors()) {
			return hoursView(me, studios.hoursForm(me.getStudioId()), block, model);
		}
		try {
			studios.addBlock(me.getStudioId(), block);
		} catch (BusinessException e) {
			model.addAttribute("erro", e.getMessage());
			return hoursView(me, studios.hoursForm(me.getStudioId()), block, model);
		}
		attributes.addFlashAttribute("mensagem", "Bloqueio criado.");
		return "redirect:/config/horarios";
	}

	@PostMapping("/bloqueios/{id}/remover")
	public String removeBlock(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id,
			RedirectAttributes attributes) {
		studios.removeBlock(me.getStudioId(), id);
		attributes.addFlashAttribute("mensagem", "Bloqueio removido.");
		return "redirect:/config/horarios";
	}

	private String hoursView(AppUserDetails me, HoursForm hours, BlockForm block, Model model) {
		model.addAttribute("form", hours);
		model.addAttribute("bloqueio", block);
		model.addAttribute("bloqueios", studios.upcomingBlocks(me.getStudioId()));
		return "configHorarios";
	}
}
