package br.com.appdepil.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(auth -> auth
				// painel: só profissional logada
				.requestMatchers("/painel/**", "/agenda/**", "/clientes/**", "/procedimentos/**", "/config/**")
				.hasRole("PROFISSIONAL")
				.requestMatchers("/verificar/reenviar").hasRole("PROFISSIONAL")
				// público: login, cadastro, ativos e a página /{slug}
				.anyRequest().permitAll())
				.formLogin(f -> f.loginPage("/entrar").loginProcessingUrl("/entrar").usernameParameter("email")
						.defaultSuccessUrl("/painel", true).failureUrl("/entrar?erro").permitAll())
				.logout(l -> l.logoutUrl("/sair").logoutSuccessUrl("/entrar?saiu"))
				.httpBasic(b -> b.disable());
		return http.build();
	}
}
