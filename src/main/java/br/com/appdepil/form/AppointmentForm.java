package br.com.appdepil.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;

public class AppointmentForm {

	@NotNull(message = "Selecione a cliente.")
	private Long clientId;

	@NotNull(message = "Selecione o procedimento.")
	private Long procedureId;

	@NotNull(message = "Informe a data.")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate date;

	@NotNull(message = "Informe a hora.")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime time;

	@Size(max = 1000)
	private String notes;

	public Long getClientId() { return clientId; }
	public void setClientId(Long clientId) { this.clientId = clientId; }
	public Long getProcedureId() { return procedureId; }
	public void setProcedureId(Long procedureId) { this.procedureId = procedureId; }
	public LocalDate getDate() { return date; }
	public void setDate(LocalDate date) { this.date = date; }
	public LocalTime getTime() { return time; }
	public void setTime(LocalTime time) { this.time = time; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
}
