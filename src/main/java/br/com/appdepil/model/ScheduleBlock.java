package br.com.appdepil.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Bloqueio pontual da agenda: férias, feriado, compromisso. */
@Entity
@Table(name = "schedule_blocks")
public class ScheduleBlock {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "studio_id")
	private Long studioId;

	@Column(name = "starts_at")
	private Instant startsAt;

	@Column(name = "ends_at")
	private Instant endsAt;

	private String reason;

	public Long getId() { return id; }
	public Long getStudioId() { return studioId; }
	public void setStudioId(Long studioId) { this.studioId = studioId; }
	public Instant getStartsAt() { return startsAt; }
	public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
	public Instant getEndsAt() { return endsAt; }
	public void setEndsAt(Instant endsAt) { this.endsAt = endsAt; }
	public String getReason() { return reason; }
	public void setReason(String reason) { this.reason = reason; }
}
