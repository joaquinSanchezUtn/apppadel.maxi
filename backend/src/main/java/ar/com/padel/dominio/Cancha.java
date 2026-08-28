package ar.com.padel.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Cancha de un complejo. */
@Entity
@Table(name = "cancha")
public class Cancha extends EntidadBase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "complejo_id")
	private Complejo complejo;

	@Column(nullable = false, length = 60)
	private String nombre;

	@Column(nullable = false)
	private boolean techada;

	@Column(nullable = false)
	private boolean activa = true;

	protected Cancha() {
		// JPA
	}

	public Cancha(Complejo complejo, String nombre, boolean techada) {
		this.complejo = complejo;
		this.nombre = nombre;
		this.techada = techada;
		this.activa = true;
	}

	@Override
	public Long getId() {
		return id;
	}

	public Complejo getComplejo() {
		return complejo;
	}

	public String getNombre() {
		return nombre;
	}

	public boolean isTechada() {
		return techada;
	}

	public boolean isActiva() {
		return activa;
	}

	public void setActiva(boolean activa) {
		this.activa = activa;
	}
}
