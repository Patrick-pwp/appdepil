package br.com.appdepil.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "clients")
public class Client {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "studio_id")
	private Long studioId;

	private String name;

	@Column(name = "phone_e164")
	private String phoneE164;

	private String email;
	private LocalDate birthdate;
	private String notes;
	private boolean active = true;

	public Long getId() { return id; }
	public Long getStudioId() { return studioId; }
	public void setStudioId(Long studioId) { this.studioId = studioId; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getPhoneE164() { return phoneE164; }
	public void setPhoneE164(String phoneE164) { this.phoneE164 = phoneE164; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public LocalDate getBirthdate() { return birthdate; }
	public void setBirthdate(LocalDate birthdate) { this.birthdate = birthdate; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
	public boolean isActive() { return active; }
	public void setActive(boolean active) { this.active = active; }
}
