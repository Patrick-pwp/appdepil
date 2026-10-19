package br.com.appdepil.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class ClientForm {
	private Long id;

	@NotBlank(message = "Informe o nome.")
	@Size(max = 120, message = "No máximo 120 caracteres.")
	private String name;

	@NotBlank(message = "Informe o telefone.")
	private String phone;

	@Email(message = "E-mail inválido.")
	@Size(max = 190)
	private String email;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@PastOrPresent(message = "A data de nascimento não pode estar no futuro.")
	private LocalDate birthdate;

	@Size(max = 1000, message = "No máximo 1000 caracteres.")
	private String notes;

	private boolean active = true;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public LocalDate getBirthdate() { return birthdate; }
	public void setBirthdate(LocalDate birthdate) { this.birthdate = birthdate; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
	public boolean isActive() { return active; }
	public void setActive(boolean active) { this.active = active; }
}
