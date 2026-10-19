package br.com.appdepil.security;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Usuária autenticada junto com o tenant (studio) a que pertence. */
public class AppUserDetails implements UserDetails {
	private static final long serialVersionUID = 1L;

	private final Long userId;
	private final Long studioId;
	private final String name;
	private final String email;
	private final String password;
	private final String role;

	public AppUserDetails(Long userId, Long studioId, String name, String email, String password, String role) {
		this.userId = userId;
		this.studioId = studioId;
		this.name = name;
		this.email = email;
		this.password = password;
		this.role = role;
	}

	public Long getUserId() { return userId; }
	public Long getStudioId() { return studioId; }
	public String getName() { return name; }

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role));
	}

	@Override
	public String getPassword() { return password; }

	@Override
	public String getUsername() { return email; }
}
