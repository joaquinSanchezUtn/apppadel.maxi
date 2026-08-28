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
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

/**
 * Reserva de un turno. La columna {@code activa} es generada por la base (STORED) a partir de
 * {@code estado}: nunca se escribe desde la aplicación, se relee tras insert/update. Es la que
 * sostiene {@code uk_reserva_turno_activa}, la tercera red del anti doble reserva.
 */
@Entity
@Table(name = "reserva")
public class Reserva extends EntidadBase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "turno_id")
	private Turno turno;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "jugador_id")
	private Jugador jugador;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 12)
	private EstadoReserva estado;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal precio;

	@Column(name = "creada_en", nullable = false, updatable = false)
	private Instant creadaEn;

	@Column(name = "cancelada_en")
	private Instant canceladaEn;

	// Hibernate debe releer esta columna tras insert/update en vez de asumir el valor en memoria,
	// porque la calcula la base (ver V1__esquema_inicial.sql).
	@Generated(event = { EventType.INSERT, EventType.UPDATE })
	@Column(name = "activa", insertable = false, updatable = false)
	private Boolean activa;

	protected Reserva() {
		// JPA
	}

	public Reserva(Turno turno, Jugador jugador, BigDecimal precio) {
		this.turno = turno;
		this.jugador = jugador;
		this.estado = EstadoReserva.CONFIRMADA;
		this.precio = precio;
		this.creadaEn = Instant.now();
	}

	@Override
	public Long getId() {
		return id;
	}

	public Turno getTurno() {
		return turno;
	}

	public Jugador getJugador() {
		return jugador;
	}

	public EstadoReserva getEstado() {
		return estado;
	}

	public void setEstado(EstadoReserva estado) {
		this.estado = estado;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public Instant getCreadaEn() {
		return creadaEn;
	}

	public Instant getCanceladaEn() {
		return canceladaEn;
	}

	public void setCanceladaEn(Instant canceladaEn) {
		this.canceladaEn = canceladaEn;
	}

	public Boolean getActiva() {
		return activa;
	}
}
