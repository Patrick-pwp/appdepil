package br.com.appdepil.service;

import br.com.appdepil.form.ClientForm;
import br.com.appdepil.model.Client;
import br.com.appdepil.repository.ClientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

	private final ClientRepository clients;

	public ClientService(ClientRepository clients) {
		this.clients = clients;
	}

	@Transactional(readOnly = true)
	public Page<Client> search(Long studioId, String q, int page) {
		String term = q == null || q.isBlank() ? null : q.trim();
		String digits = term == null ? "" : term.replaceAll("\\D", "");
		// sem dígitos, o filtro por telefone não pode casar com tudo ('%%')
		String phoneTerm = digits.isEmpty() ? "no-match" : digits;
		return clients.search(studioId, term, phoneTerm, PageRequest.of(Math.max(page, 0), 15));
	}

	@Transactional(readOnly = true)
	public Client get(Long studioId, Long id) {
		return clients.findByIdAndStudioId(id, studioId).orElseThrow(() -> new BusinessException("Cliente não encontrada."));
	}

	@Transactional
	public Client save(Long studioId, ClientForm form) {
		String phone = PhoneUtil.normalize(form.getPhone());
		if (phone == null) {
			throw new BusinessException("Telefone inválido. Use DDD + número.");
		}
		Client client = form.getId() == null ? new Client() : get(studioId, form.getId());
		// RF-13: telefone único por conta
		clients.findByStudioIdAndPhoneE164(studioId, phone).filter(c -> !c.getId().equals(client.getId()))
				.ifPresent(c -> {
					throw new BusinessException("Já existe a cliente " + c.getName() + " com este telefone.");
				});
		client.setStudioId(studioId); // nunca vem do formulário (RN-01)
		client.setName(form.getName().trim());
		client.setPhoneE164(phone);
		client.setEmail(blankToNull(form.getEmail()));
		client.setBirthdate(form.getBirthdate());
		client.setNotes(blankToNull(form.getNotes()));
		client.setActive(form.isActive());
		return clients.save(client);
	}

	public ClientForm toForm(Client c) {
		ClientForm f = new ClientForm();
		f.setId(c.getId());
		f.setName(c.getName());
		f.setPhone(c.getPhoneE164());
		f.setEmail(c.getEmail());
		f.setBirthdate(c.getBirthdate());
		f.setNotes(c.getNotes());
		f.setActive(c.isActive());
		return f;
	}

	private static String blankToNull(String s) {
		return s == null || s.isBlank() ? null : s.trim();
	}
}
