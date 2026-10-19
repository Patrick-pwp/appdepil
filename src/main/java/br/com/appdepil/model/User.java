package br.com.appdepil.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;

	@Column(unique = true)
	private String email;

	private String password;

	private String phone;

	@Enumerated(EnumType.STRING)
	private Role role = Role.PROFISSIONAL;

	private String timezone;

	@Column(name = "created_at")
	private Instant createdAt = Instant.now();

	@Column(name = "email_verified_at")
	private Instant emailVerifiedAt;

	public Long getId() { return id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public Role getRole() { return role; }
	public void setRole(Role role) { this.role = role; }
	public String getTimezone() { return timezone; }
	public void setTimezone(String timezone) { this.timezone = timezone; }
	public Instant getCreatedAt() { return createdAt; }
	public Instant getEmailVerifiedAt() { return emailVerifiedAt; }
	public void setEmailVerifiedAt(Instant emailVerifiedAt) { this.emailVerifiedAt = emailVerifiedAt; }
}
