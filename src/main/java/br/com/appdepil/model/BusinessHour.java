package br.com.appdepil.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalTime;

/** Horário de funcionamento de um dia da semana (1 = segunda ... 7 = domingo, como {@link java.time.DayOfWeek}). */
@Entity
@Table(name = "business_hours")
public class BusinessHour {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "studio_id")
	private Long studioId;

	private int weekday;

	@Column(name = "opens_at")
	private LocalTime opensAt;

	@Column(name = "closes_at")
	private LocalTime closesAt;

	@Column(name = "break_start")
	private LocalTime breakStart;

	@Column(name = "break_end")
	private LocalTime breakEnd;

	@Column(name = "is_closed")
	private boolean closed;

	public Long getId() { return id; }
	public Long getStudioId() { return studioId; }
	public void setStudioId(Long studioId) { this.studioId = studioId; }
	public int getWeekday() { return weekday; }
	public void setWeekday(int weekday) { this.weekday = weekday; }
	public LocalTime getOpensAt() { return opensAt; }
	public void setOpensAt(LocalTime opensAt) { this.opensAt = opensAt; }
	public LocalTime getClosesAt() { return closesAt; }
	public void setClosesAt(LocalTime closesAt) { this.closesAt = closesAt; }
	public LocalTime getBreakStart() { return breakStart; }
	public void setBreakStart(LocalTime breakStart) { this.breakStart = breakStart; }
	public LocalTime getBreakEnd() { return breakEnd; }
	public void setBreakEnd(LocalTime breakEnd) { this.breakEnd = breakEnd; }
	public boolean isClosed() { return closed; }
	public void setClosed(boolean closed) { this.closed = closed; }
}
