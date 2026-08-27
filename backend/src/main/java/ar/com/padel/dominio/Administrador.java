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
import java.time.Instant;

/** Un jugador puede administrar un complejo. En v0 se carga a mano (seed). */
@Entity
@Table(name = "administrador")
public class Administrador extends EntidadBase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "jugador_id")
	private Jugador jugador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "complejo_id")
	private Complejo complejo;

	@Column(name = "creado_en", nullable = false, updatable = false)
	private Instant creadoEn;

	protected Administrador() {
		// JPA
	}

	public Administrador(Jugador jugador, Complejo complejo) {
		this.jugador = jugador;
		this.complejo = complejo;
		this.creadoEn = Instant.now();
	}

	@Override
	public Long getId() {
		return id;
	}

	public Jugador getJugador() {
		return jugador;
	}

	public Complejo getComplejo() {
		return complejo;
	}

	public Instant getCreadoEn() {
		return creadoEn;
	}
}
