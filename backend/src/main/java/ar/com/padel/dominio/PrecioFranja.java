package ar.com.padel.dominio;

import ar.com.padel.dominio.convertidor.DiaSemanaConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Precio de una cancha para un día de la semana y una franja horaria. */
@Entity
@Table(name = "precio_franja")
public class PrecioFranja extends EntidadBase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cancha_id")
	private Cancha cancha;

	// El esquema declara TINYINT: sin JdbcTypeCode, Hibernate valida contra INTEGER y falla el arranque.
	@Convert(converter = DiaSemanaConverter.class)
	@JdbcTypeCode(SqlTypes.TINYINT)
	@Column(name = "dia_semana", nullable = false)
	private DayOfWeek diaSemana;

	@Column(name = "hora_desde", nullable = false)
	private LocalTime horaDesde;

	@Column(name = "hora_hasta", nullable = false)
	private LocalTime horaHasta;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal precio;

	protected PrecioFranja() {
		// JPA
	}

	public PrecioFranja(Cancha cancha, DayOfWeek diaSemana, LocalTime horaDesde, LocalTime horaHasta, BigDecimal precio) {
		this.cancha = cancha;
		this.diaSemana = diaSemana;
		this.horaDesde = horaDesde;
		this.horaHasta = horaHasta;
		this.precio = precio;
	}

	@Override
	public Long getId() {
		return id;
	}

	public Cancha getCancha() {
		return cancha;
	}

	public DayOfWeek getDiaSemana() {
		return diaSemana;
	}

	public LocalTime getHoraDesde() {
		return horaDesde;
	}

	public LocalTime getHoraHasta() {
		return horaHasta;
	}

	public BigDecimal getPrecio() {
		return precio;
	}
}
