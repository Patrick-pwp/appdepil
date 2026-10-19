package br.com.appdepil.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class ProcedureForm {
	private Long id;

	@NotBlank(message = "Informe o nome.")
	@Size(max = 120, message = "No máximo 120 caracteres.")
	private String name;

	@NotNull(message = "Informe o valor cobrado.")
	@DecimalMin(value = "0.00", message = "O valor não pode ser negativo.")
	private BigDecimal price;

	@NotNull(message = "Informe o custo.")
	@DecimalMin(value = "0.00", message = "O custo não pode ser negativo.")
	private BigDecimal cost;

	@NotNull(message = "Informe a duração em minutos.")
	@Min(value = 5, message = "A duração mínima é de 5 minutos.")
	@Max(value = 480, message = "A duração máxima é de 480 minutos.")
	private Integer durationMinutes;

	private boolean publicVisible = true;
	private boolean active = true;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public BigDecimal getPrice() { return price; }
	public void setPrice(BigDecimal price) { this.price = price; }
	public BigDecimal getCost() { return cost; }
	public void setCost(BigDecimal cost) { this.cost = cost; }
	public Integer getDurationMinutes() { return durationMinutes; }
	public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
	public boolean isPublicVisible() { return publicVisible; }
	public void setPublicVisible(boolean publicVisible) { this.publicVisible = publicVisible; }
	public boolean isActive() { return active; }
	public void setActive(boolean active) { this.active = active; }
}
