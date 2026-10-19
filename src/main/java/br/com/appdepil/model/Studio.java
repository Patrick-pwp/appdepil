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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.ZoneId;

/** O tenant: cada profissional tem um studio e todo dado de negócio aponta para ele. */
@Entity
@Table(name = "studios")
public class Studio {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	private String name;

	@Column(unique = true)
	private String slug;

	private String address;
	private String cep;
	private String city;
	private String state;

	private String logo;

	@Enumerated(EnumType.STRING)
	private StudioStatus status = StudioStatus.AGUARDANDO_VERIFICACAO;

	@Column(name = "min_advance_hours")
	private int minAdvanceHours = 2;

	@Column(name = "deleted_at")
	private Instant deletedAt;

	public ZoneId zone() {
		return ZoneId.of(user.getTimezone());
	}

	public Long getId() { return id; }
	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }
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
	public String getLogo() { return logo; }
	public void setLogo(String logo) { this.logo = logo; }
	public StudioStatus getStatus() { return status; }
	public void setStatus(StudioStatus status) { this.status = status; }
	public boolean isActive() { return status == StudioStatus.ATIVO && deletedAt == null; }
	public int getMinAdvanceHours() { return minAdvanceHours; }
	public void setMinAdvanceHours(int minAdvanceHours) { this.minAdvanceHours = minAdvanceHours; }
	public Instant getDeletedAt() { return deletedAt; }
	public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }
}
