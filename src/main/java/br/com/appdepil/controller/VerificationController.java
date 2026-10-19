package br.com.appdepil.controller;

import br.com.appdepil.security.AppUserDetails;
import br.com.appdepil.service.BusinessException;
import br.com.appdepil.service.RateLimiter;
import br.com.appdepil.service.VerificationService;
import java.time.Duration;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class VerificationController {

	private final VerificationService verification;
	private final RateLimiter limiter;

	public VerificationController(VerificationService verification, RateLimiter limiter) {
		this.verification = verification;
		this.limiter = limiter;
	}

	@GetMapping("/verificar/{token}")
	public String verify(@PathVariable String token, RedirectAttributes attributes) {
		verification.verify(token);
		attributes.addFlashAttribute("mensagem", "E-mail confirmado! Sua página de agendamento já está no ar.");
		return "redirect:/entrar";
	}

	@PostMapping("/verificar/reenviar")
	public String resend(@AuthenticationPrincipal AppUserDetails me, RedirectAttributes attributes) {
		if (!limiter.tryAcquire("verif-resend:" + me.getUserId(), 3, Duration.ofHours(1))) {
			throw new BusinessException("Muitos reenvios. Tente novamente mais tarde.");
		}
		verification.resend(me.getUserId());
		attributes.addFlashAttribute("mensagem", "Enviamos um novo link para o seu e-mail.");
		return "redirect:/painel";
	}
}
