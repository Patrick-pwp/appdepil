package br.com.appdepil.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "procedures")
public class Procedure {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "studio_id")
	private Long studioId;

	private String name;

	@Column(name = "price_cents")
	private long priceCents;

	@Column(name = "cost_cents")
	private long costCents;

	@Column(name = "duration_minutes")
	private int durationMinutes;

	@Column(name = "is_public")
	private boolean publicVisible = true;

	private boolean active = true;

	/** RN-04: lucro é sempre derivado. */
	public long getProfitCents() {
		return priceCents - costCents;
	}

	public int getMarginPercent() {
		return priceCents == 0 ? 0 : (int) Math.round(getProfitCents() * 100.0 / priceCents);
	}

	public Long getId() { return id; }
	public Long getStudioId() { return studioId; }
	public void setStudioId(Long studioId) { this.studioId = studioId; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public long getPriceCents() { return priceCents; }
	public void setPriceCents(long priceCents) { this.priceCents = priceCents; }
	public long getCostCents() { return costCents; }
	public void setCostCents(long costCents) { this.costCents = costCents; }
	public int getDurationMinutes() { return durationMinutes; }
	public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
	public boolean isPublicVisible() { return publicVisible; }
	public void setPublicVisible(boolean publicVisible) { this.publicVisible = publicVisible; }
	public boolean isActive() { return active; }
	public void setActive(boolean active) { this.active = active; }
}
