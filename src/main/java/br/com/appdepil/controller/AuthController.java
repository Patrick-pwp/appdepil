package br.com.appdepil.controller;

import br.com.appdepil.form.RegistrationForm;
import br.com.appdepil.service.BusinessException;
import br.com.appdepil.service.StudioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

	private final StudioService studios;

	public AuthController(StudioService studios) {
		this.studios = studios;
	}

	@GetMapping("/")
	public String home() {
		return "home";
	}

	@GetMapping("/entrar")
	public String login() {
		return "entrar";
	}

	@GetMapping("/cadastrar")
	public String registerForm(Model model) {
		model.addAttribute("form", new RegistrationForm());
		return "cadastrar";
	}

	@PostMapping("/cadastrar")
	public String register(@Valid RegistrationForm form, BindingResult result, Model model,
			RedirectAttributes attributes) {
		model.addAttribute("form", form);
		if (result.hasErrors()) {
			return "cadastrar";
		}
		try {
			studios.register(form);
		} catch (BusinessException e) {
			model.addAttribute("erro", e.getMessage());
			return "cadastrar";
		}
		attributes.addFlashAttribute("mensagem", "Conta criada! Entre com seu e-mail e senha.");
		return "redirect:/entrar";
	}
}
