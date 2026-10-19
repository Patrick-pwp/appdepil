package br.com.appdepil.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

	@NotBlank(message = "Informe seu nome.")
	@Size(max = 120)
	private String name;

	@NotBlank(message = "Informe o e-mail.")
	@Email(message = "E-mail inválido.")
	private String email;

	@NotBlank(message = "Informe o telefone.")
	private String phone;

	@NotBlank(message = "Informe a senha.")
	@Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres.")
	private String password;

	@NotBlank(message = "Informe o nome do seu espaço.")
	@Size(max = 120)
	private String studioName;

	/** Endereço público: appdepil.com.br/{slug}. Em branco = gerado do nome do espaço. */
	@Size(max = 60)
	private String slug;

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
	public String getStudioName() { return studioName; }
	public void setStudioName(String studioName) { this.studioName = studioName; }
	public String getSlug() { return slug; }
	public void setSlug(String slug) { this.slug = slug; }
}
