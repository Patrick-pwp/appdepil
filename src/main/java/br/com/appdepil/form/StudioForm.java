package br.com.appdepil.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StudioForm {

	@NotBlank(message = "Informe o nome do espaço.")
	@Size(max = 120)
	private String name;

	@NotBlank(message = "Informe o endereço público.")
	private String slug;

	@Size(max = 190)
	private String address;

	@Size(max = 9)
	private String cep;

	@Size(max = 80)
	private String city;

	@Size(max = 2, message = "Use a sigla do estado.")
	private String state;

	@Min(value = 0, message = "Mínimo 0.")
	@Max(value = 72, message = "Máximo 72 horas.")
	private int minAdvanceHours = 2;

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getSlug() { return slug; }
	public void setSlug(String slug) { this.slug = slug; }
	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = address; }
	public String getCep() { return cep; }
	public void setCep(String cep) { this.cep = cep; }
	public String getCity() { return city; }
	public void setCity(String city) { this.city = city; }
	public String getState() { return state; }
	public void setState(String state) { this.state = state; }
	public int getMinAdvanceHours() { return minAdvanceHours; }
	public void setMinAdvanceHours(int minAdvanceHours) { this.minAdvanceHours = minAdvanceHours; }
}
