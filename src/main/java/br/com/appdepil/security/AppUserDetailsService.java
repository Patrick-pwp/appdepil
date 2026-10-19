package br.com.appdepil.security;

import br.com.appdepil.repository.StudioRepository;
import br.com.appdepil.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppUserDetailsService implements UserDetailsService {

	private final UserRepository users;
	private final StudioRepository studios;

	public AppUserDetailsService(UserRepository users, StudioRepository studios) {
		this.users = users;
		this.studios = studios;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String email) {
		var user = users.findByEmailIgnoreCase(email.trim())
				.orElseThrow(() -> new UsernameNotFoundException("Usuária não encontrada"));
		var studio = studios.findByUserIdAndDeletedAtIsNull(user.getId())
				.orElseThrow(() -> new UsernameNotFoundException("Conta desativada"));
		return new AppUserDetails(user.getId(), studio.getId(), user.getName(), user.getEmail(), user.getPassword(),
				user.getRole().name());
	}
}
