package br.com.appdepil.controller;

import br.com.appdepil.model.Studio;
import br.com.appdepil.security.AppUserDetails;
import br.com.appdepil.service.BusinessException;
import br.com.appdepil.service.NotFoundException;
import br.com.appdepil.service.StudioService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalAdvice {

	private final StudioService studios;

	public GlobalAdvice(StudioService studios) {
		this.studios = studios;
	}

	/** Disponibiliza o tenant da usuária logada para todos os templates do painel. */
	@ModelAttribute("studio")
	public Studio studio(@AuthenticationPrincipal AppUserDetails me) {
		return me == null ? null : studios.get(me.getStudioId());
	}

	@ExceptionHandler(NotFoundException.class)
	public ModelAndView notFound(NotFoundException e) {
		ModelAndView mv = new ModelAndView("erro");
		mv.setStatus(HttpStatus.NOT_FOUND);
		mv.addObject("mensagem", e.getMessage());
		return mv;
	}

	@ExceptionHandler(BusinessException.class)
	public ModelAndView business(BusinessException e) {
		ModelAndView mv = new ModelAndView("erro");
		mv.setStatus(HttpStatus.BAD_REQUEST);
		mv.addObject("mensagem", e.getMessage());
		return mv;
	}
}
