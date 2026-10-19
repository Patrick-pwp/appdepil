package br.com.appdepil.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "appointments")
public class Appointment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "studio_id")
	private Long studioId;

	@Column(name = "professional_id")
	private Long professionalId;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "client_id")
	private Client client;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "procedure_id")
	private Procedure procedure;

	@Column(name = "starts_at")
	private Instant startsAt;

	@Column(name = "ends_at")
	private Instant endsAt;

	@Enumerated(EnumType.STRING)
	private AppointmentStatus status;

	@Enumerated(EnumType.STRING)
	private AppointmentSource source;

	@Column(name = "is_paid")
	private boolean paid;

	@Column(name = "paid_at")
	private Instant paidAt;

	/** RN-03: cópias congeladas do procedimento no momento da criação. */
	@Column(name = "price_cents")
	private long priceCents;

	@Column(name = "cost_cents")
	private long costCents;

	@Column(name = "duration_minutes")
	private int durationMinutes;

	private String notes;

	@Column(name = "confirmed_at")
	private Instant confirmedAt;

	@Column(name = "canceled_reason")
	private String canceledReason;

	public long getProfitCents() {
		return priceCents - costCents;
	}

	public Long getId() { return id; }
	public Long getStudioId() { return studioId; }
	public void setStudioId(Long studioId) { this.studioId = studioId; }
	public Long getProfessionalId() { return professionalId; }
	public void setProfessionalId(Long professionalId) { this.professionalId = professionalId; }
	public Client getClient() { return client; }
	public void setClient(Client client) { this.client = client; }
	public Procedure getProcedure() { return procedure; }
	public void setProcedure(Procedure procedure) { this.procedure = procedure; }
	public Instant getStartsAt() { return startsAt; }
	public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
	public Instant getEndsAt() { return endsAt; }
	public void setEndsAt(Instant endsAt) { this.endsAt = endsAt; }
	public AppointmentStatus getStatus() { return status; }
	public void setStatus(AppointmentStatus status) { this.status = status; }
	public AppointmentSource getSource() { return source; }
	public void setSource(AppointmentSource source) { this.source = source; }
	public boolean isPaid() { return paid; }
	public void setPaid(boolean paid) { this.paid = paid; }
	public Instant getPaidAt() { return paidAt; }
	public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
	public long getPriceCents() { return priceCents; }
	public void setPriceCents(long priceCents) { this.priceCents = priceCents; }
	public long getCostCents() { return costCents; }
	public void setCostCents(long costCents) { this.costCents = costCents; }
	public int getDurationMinutes() { return durationMinutes; }
	public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
	public Instant getConfirmedAt() { return confirmedAt; }
	public void setConfirmedAt(Instant confirmedAt) { this.confirmedAt = confirmedAt; }
	public String getCanceledReason() { return canceledReason; }
	public void setCanceledReason(String canceledReason) { this.canceledReason = canceledReason; }
}
