package ar.com.padel.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Complejo de pádel: agrupa canchas y define horario general, duración de turno y ventana de
 * reserva (días de anticipación). Identificado públicamente por {@code slug} (URLs de la grilla).
 */
@Entity
@Table(name = "complejo")
public class Complejo extends EntidadBase {

	// Fecha ancla neutra para calcular minutosDeJornada() sin depender de una fecha real: la
	// aritmética de cierreDe() es una simple suma de minutos, así que cualquier fecha sirve.
	private static final LocalDate FECHA_ANCLA = LocalDate.of(2000, 1, 1);

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 80)
	private String slug;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Column(nullable = false, length = 200)
	private String direccion;

	@Column(nullable = false, length = 80)
	private String zona;

	@Column(length = 30)
	private String telefono;

	@Column(name = "hora_apertura", nullable = false)
	private LocalTime horaApertura;

	@Column(name = "hora_cierre", nullable = false)
	private LocalTime horaCierre;

	// TRUE cuando el cierre cae después de medianoche (ej. 00:30): horaCierre se interpreta
	// como una hora del día siguiente a aquel en que arrancó la jornada (ver cierreDe()).
	@Column(name = "cierre_dia_siguiente", nullable = false)
	private boolean cierreDiaSiguiente;

	// El esquema declara SMALLINT: sin esto, Hibernate valida contra INTEGER y falla el arranque.
	@JdbcTypeCode(SqlTypes.SMALLINT)
	@Column(name = "duracion_turno_min", nullable = false)
	private Integer duracionTurnoMin;

	@JdbcTypeCode(SqlTypes.SMALLINT)
	@Column(name = "dias_anticipacion", nullable = false)
	private Integer diasAnticipacion;

	@Column(nullable = false)
	private boolean activo = true;

	@Column(name = "creado_en", nullable = false, updatable = false)
	private Instant creadoEn;

	protected Complejo() {
		// JPA
	}

	public Complejo(String slug, String nombre, String direccion, String zona, String telefono,
			LocalTime horaApertura, LocalTime horaCierre, boolean cierreDiaSiguiente,
			Integer duracionTurnoMin, Integer diasAnticipacion) {
		this.slug = slug;
		this.nombre = nombre;
		this.direccion = direccion;
		this.zona = zona;
		this.telefono = telefono;
		this.horaApertura = horaApertura;
		this.horaCierre = horaCierre;
		this.cierreDiaSiguiente = cierreDiaSiguiente;
		this.duracionTurnoMin = duracionTurnoMin;
		this.diasAnticipacion = diasAnticipacion;
		this.activo = true;
		this.creadoEn = Instant.now();
	}

	/**
	 * Momento exacto de cierre para la jornada que arranca en {@code fecha}. Si el cierre cruza
	 * medianoche, cae en el día siguiente (ver docs/seed/datos-complejos-mdq.md).
	 */
	public LocalDateTime cierreDe(LocalDate fecha) {
		LocalDate diaDeCierre = cierreDiaSiguiente ? fecha.plusDays(1) : fecha;
		return diaDeCierre.atTime(horaCierre);
	}

	/** Minutos totales de la jornada operativa, de apertura a cierre. */
	public long minutosDeJornada() {
		return Duration.between(FECHA_ANCLA.atTime(horaApertura), cierreDe(FECHA_ANCLA)).toMinutes();
	}

	@Override
	public Long getId() {
		return id;
	}

	public String getSlug() {
		return slug;
	}

	public String getNombre() {
		return nombre;
	}

	public String getDireccion() {
		return direccion;
	}

	public String getZona() {
		return zona;
	}

	public String getTelefono() {
		return telefono;
	}

	public LocalTime getHoraApertura() {
		return horaApertura;
	}

	public LocalTime getHoraCierre() {
		return horaCierre;
	}

	public boolean isCierreDiaSiguiente() {
		return cierreDiaSiguiente;
	}

	public Integer getDuracionTurnoMin() {
		return duracionTurnoMin;
	}

	public Integer getDiasAnticipacion() {
		return diasAnticipacion;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}

	public Instant getCreadoEn() {
		return creadoEn;
	}
}
