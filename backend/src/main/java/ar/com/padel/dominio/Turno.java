package ar.com.padel.dominio;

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
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Turno materializado: una franja horaria concreta de una cancha, con estado y precio congelado.
 *
 * {@code version} es la segunda red del anti doble reserva (optimistic locking); la primera
 * red es el UPDATE atómico de {@link ar.com.padel.repositorio.TurnoRepository#reservarSiLibre}.
 */
@Entity
@Table(name = "turno")
public class Turno extends EntidadBase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cancha_id")
	private Cancha cancha;

	// Denormalizado a propósito: la grilla por complejo+fecha evita el join con cancha.
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "complejo_id")
	private Complejo complejo;

	@Column(nullable = false)
	private LocalDateTime inicio;

	@Column(nullable = false)
	private LocalDateTime fin;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 12)
	private EstadoTurno estado;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal precio;

	@Version
	@Column(nullable = false)
	private Long version;

	protected Turno() {
		// JPA
	}

	public Turno(Cancha cancha, Complejo complejo, LocalDateTime inicio, LocalDateTime fin,
			EstadoTurno estado, BigDecimal precio) {
		this.cancha = cancha;
		this.complejo = complejo;
		this.inicio = inicio;
		this.fin = fin;
		this.estado = estado;
		this.precio = precio;
	}

	@Override
	public Long getId() {
		return id;
	}

	public Cancha getCancha() {
		return cancha;
	}

	public Complejo getComplejo() {
		return complejo;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public LocalDateTime getFin() {
		return fin;
	}

	public EstadoTurno getEstado() {
		return estado;
	}

	public void setEstado(EstadoTurno estado) {
		this.estado = estado;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public Long getVersion() {
		return version;
	}
}
