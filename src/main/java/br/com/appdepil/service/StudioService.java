package br.com.appdepil.service;

import br.com.appdepil.form.BlockForm;
import br.com.appdepil.form.HoursForm;
import br.com.appdepil.form.RegistrationForm;
import br.com.appdepil.form.StudioForm;
import br.com.appdepil.model.BusinessHour;
import br.com.appdepil.model.Role;
import br.com.appdepil.model.ScheduleBlock;
import br.com.appdepil.model.Studio;
import br.com.appdepil.model.User;
import br.com.appdepil.repository.BusinessHourRepository;
import br.com.appdepil.repository.ScheduleBlockRepository;
import br.com.appdepil.repository.StudioRepository;
import br.com.appdepil.repository.UserRepository;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudioService {

	private final UserRepository users;
	private final StudioRepository studios;
	private final BusinessHourRepository hours;
	private final ScheduleBlockRepository blocks;
	private final PasswordEncoder encoder;
	private final VerificationService verification;
	private final String defaultTimezone;

	public StudioService(UserRepository users, StudioRepository studios, BusinessHourRepository hours,
			ScheduleBlockRepository blocks, PasswordEncoder encoder, VerificationService verification,
			@Value("${appdepil.default-timezone}") String defaultTimezone) {
		this.users = users;
		this.studios = studios;
		this.hours = hours;
		this.blocks = blocks;
		this.encoder = encoder;
		this.verification = verification;
		this.defaultTimezone = defaultTimezone;
	}

	/** RF-01: cria a profissional, o studio (tenant) e a grade padrão de horários. */
	@Transactional
	public Studio register(RegistrationForm form) {
		String email = form.getEmail().trim().toLowerCase();
		if (users.existsByEmailIgnoreCase(email)) {
			throw new BusinessException("Já existe uma conta com este e-mail.");
		}
		String phone = PhoneUtil.normalize(form.getPhone());
		if (phone == null) {
			throw new BusinessException("Telefone inválido. Use DDD + número.");
		}
		String slug = form.getSlug() == null || form.getSlug().isBlank() ? SlugUtil.from(form.getStudioName())
				: SlugUtil.from(form.getSlug());
		validateSlug(slug, null);

		User user = new User();
		user.setName(form.getName().trim());
		user.setEmail(email);
		user.setPhone(phone);
		user.setPassword(encoder.encode(form.getPassword()));
		user.setRole(Role.PROFISSIONAL);
		user.setTimezone(defaultTimezone);
		users.save(user);

		Studio studio = new Studio();
		studio.setUser(user);
		studio.setName(form.getStudioName().trim());
		studio.setSlug(slug);
		studios.save(studio);

		for (int day = 1; day <= 7; day++) {
			BusinessHour h = new BusinessHour();
			h.setStudioId(studio.getId());
			h.setWeekday(day);
			boolean weekday = day <= 5;
			h.setClosed(!weekday);
			if (weekday) {
				h.setOpensAt(LocalTime.of(9, 0));
				h.setClosesAt(LocalTime.of(18, 0));
				h.setBreakStart(LocalTime.of(12, 0));
				h.setBreakEnd(LocalTime.of(13, 0));
			}
			hours.save(h);
		}
		verification.sendVerification(user);
		return studio;
	}

	@Transactional(readOnly = true)
	public Studio get(Long studioId) {
		return studios.findById(studioId).filter(s -> s.getDeletedAt() == null)
				.orElseThrow(() -> new BusinessException("Conta não encontrada."));
	}

	@Transactional(readOnly = true)
	public Studio getBySlug(String slug) {
		// RF-04: só contas com e-mail verificado (e não suspensas) têm página pública
		return studios.findBySlugAndDeletedAtIsNull(slug).filter(Studio::isActive)
				.orElseThrow(() -> new NotFoundException("Página não encontrada."));
	}

	@Transactional
	public Studio updateProfile(Long studioId, StudioForm form) {
		Studio s = get(studioId);
		String slug = SlugUtil.from(form.getSlug());
		validateSlug(slug, s);
		s.setName(form.getName().trim());
		s.setSlug(slug);
		s.setAddress(blankToNull(form.getAddress()));
		s.setCep(blankToNull(form.getCep()));
		s.setCity(blankToNull(form.getCity()));
		s.setState(form.getState() == null || form.getState().isBlank() ? null : form.getState().trim().toUpperCase());
		s.setMinAdvanceHours(form.getMinAdvanceHours());
		return s;
	}

	public StudioForm toForm(Studio s) {
		StudioForm f = new StudioForm();
		f.setName(s.getName());
		f.setSlug(s.getSlug());
		f.setAddress(s.getAddress());
		f.setCep(s.getCep());
		f.setCity(s.getCity());
		f.setState(s.getState());
		f.setMinAdvanceHours(s.getMinAdvanceHours());
		return f;
	}

	private void validateSlug(String slug, Studio current) {
		if (!SlugUtil.isValid(slug)) {
			throw new BusinessException(
					"Endereço inválido ou reservado. Use de 3 a 60 letras minúsculas, números e hífens.");
		}
		if ((current == null || !slug.equals(current.getSlug())) && studios.existsBySlug(slug)) {
			throw new BusinessException("Este endereço já está em uso.");
		}
	}

	// ---- horários de funcionamento (RF-35) ----

	@Transactional(readOnly = true)
	public HoursForm hoursForm(Long studioId) {
		HoursForm form = new HoursForm();
		for (BusinessHour h : hours.findByStudioIdOrderByWeekdayAsc(studioId)) {
			HoursForm.Day d = new HoursForm.Day();
			d.setWeekday(h.getWeekday());
			d.setClosed(h.isClosed());
			d.setOpensAt(h.getOpensAt());
			d.setClosesAt(h.getClosesAt());
			d.setBreakStart(h.getBreakStart());
			d.setBreakEnd(h.getBreakEnd());
			form.getDays().add(d);
		}
		return form;
	}

	@Transactional
	public void saveHours(Long studioId, HoursForm form) {
		for (HoursForm.Day d : form.getDays()) {
			BusinessHour h = hours.findByStudioIdAndWeekday(studioId, d.getWeekday())
					.orElseThrow(() -> new BusinessException("Dia inválido."));
			if (!d.isClosed()) {
				if (d.getOpensAt() == null || d.getClosesAt() == null || !d.getOpensAt().isBefore(d.getClosesAt())) {
					throw new BusinessException("Informe abertura antes do fechamento em cada dia aberto.");
				}
				boolean hasBreak = d.getBreakStart() != null || d.getBreakEnd() != null;
				if (hasBreak && (d.getBreakStart() == null || d.getBreakEnd() == null
						|| !d.getBreakStart().isBefore(d.getBreakEnd()))) {
					throw new BusinessException("O intervalo precisa de início antes do fim.");
				}
			}
			h.setClosed(d.isClosed());
			h.setOpensAt(d.isClosed() ? null : d.getOpensAt());
			h.setClosesAt(d.isClosed() ? null : d.getClosesAt());
			h.setBreakStart(d.isClosed() ? null : d.getBreakStart());
			h.setBreakEnd(d.isClosed() ? null : d.getBreakEnd());
		}
	}

	// ---- bloqueios (RF-36) ----

	@Transactional(readOnly = true)
	public List<ScheduleBlock> upcomingBlocks(Long studioId) {
		return blocks.findByStudioIdAndEndsAtAfterOrderByStartsAtAsc(studioId, Instant.now());
	}

	@Transactional
	public ScheduleBlock addBlock(Long studioId, BlockForm form) {
		Studio s = get(studioId);
		if (!form.getEndsAt().isAfter(form.getStartsAt())) {
			throw new BusinessException("O fim do bloqueio precisa ser depois do início.");
		}
		ScheduleBlock b = new ScheduleBlock();
		b.setStudioId(studioId);
		b.setStartsAt(form.getStartsAt().atZone(s.zone()).toInstant());
		b.setEndsAt(form.getEndsAt().atZone(s.zone()).toInstant());
		b.setReason(blankToNull(form.getReason()));
		return blocks.save(b);
	}

	@Transactional
	public void removeBlock(Long studioId, Long id) {
		blocks.delete(blocks.findByIdAndStudioId(id, studioId).orElseThrow(() -> new BusinessException("Bloqueio não encontrado.")));
	}

	private static String blankToNull(String s) {
		return s == null || s.isBlank() ? null : s.trim();
	}
}
