package br.com.appdepil.service;

import br.com.appdepil.form.ProcedureForm;
import br.com.appdepil.model.Procedure;
import br.com.appdepil.repository.ProcedureRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProcedureService {

	private final ProcedureRepository procedures;

	public ProcedureService(ProcedureRepository procedures) {
		this.procedures = procedures;
	}

	@Transactional(readOnly = true)
	public List<Procedure> list(Long studioId) {
		return procedures.findByStudioIdOrderByNameAsc(studioId);
	}

	@Transactional(readOnly = true)
	public List<Procedure> listActive(Long studioId) {
		return procedures.findByStudioIdAndActiveTrueOrderByNameAsc(studioId);
	}

	@Transactional(readOnly = true)
	public List<Procedure> listPublic(Long studioId) {
		return procedures.findByStudioIdAndActiveTrueAndPublicVisibleTrueOrderByNameAsc(studioId);
	}

	@Transactional(readOnly = true)
	public Procedure get(Long studioId, Long id) {
		return procedures.findByIdAndStudioId(id, studioId)
				.orElseThrow(() -> new BusinessException("Procedimento não encontrado."));
	}

	/** RF-22: nunca apagamos; só inativamos, para preservar o histórico. */
	@Transactional
	public Procedure save(Long studioId, ProcedureForm form) {
		Procedure p = form.getId() == null ? new Procedure() : get(studioId, form.getId());
		p.setStudioId(studioId);
		p.setName(form.getName().trim());
		p.setPriceCents(toCents(form.getPrice()));
		p.setCostCents(toCents(form.getCost()));
		p.setDurationMinutes(form.getDurationMinutes());
		p.setPublicVisible(form.isPublicVisible());
		p.setActive(form.isActive());
		return procedures.save(p);
	}

	@Transactional
	public void setActive(Long studioId, Long id, boolean active) {
		get(studioId, id).setActive(active);
	}

	public ProcedureForm toForm(Procedure p) {
		ProcedureForm f = new ProcedureForm();
		f.setId(p.getId());
		f.setName(p.getName());
		f.setPrice(BigDecimal.valueOf(p.getPriceCents(), 2));
		f.setCost(BigDecimal.valueOf(p.getCostCents(), 2));
		f.setDurationMinutes(p.getDurationMinutes());
		f.setPublicVisible(p.isPublicVisible());
		f.setActive(p.isActive());
		return f;
	}

	/** RN-14: dinheiro em centavos, nunca float. */
	static long toCents(BigDecimal value) {
		return value.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
	}
}
