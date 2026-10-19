package br.com.appdepil.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public class BlockForm {

	@NotNull(message = "Informe o início.")
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime startsAt;

	@NotNull(message = "Informe o fim.")
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime endsAt;

	@Size(max = 190)
	private String reason;

	public LocalDateTime getStartsAt() { return startsAt; }
	public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }
	public LocalDateTime getEndsAt() { return endsAt; }
	public void setEndsAt(LocalDateTime endsAt) { this.endsAt = endsAt; }
	public String getReason() { return reason; }
	public void setReason(String reason) { this.reason = reason; }
}
