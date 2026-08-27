package ar.com.padel.dominio;

import ar.com.padel.dominio.convertidor.DiaSemanaConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Bloqueo puntual o recurrente de una cancha (o de todo el complejo si {@code cancha} es null).
 * Se crea en el Paso 0 pero la aplicación a turnos es Paso 6.
 */
@Entity
@Table(name = "bloqueo")
public class Bloqueo extends EntidadBase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "complejo_id")
	private Complejo complejo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cancha_id")
	private Cancha cancha;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 12)
	private TipoBloqueo tipo;

	private LocalDateTime desde;

	private LocalDateTime hasta;

	@Convert(converter = DiaSemanaConverter.class)
	@JdbcTypeCode(SqlTypes.TINYINT)
	@Column(name = "dia_semana")
	private DayOfWeek diaSemana;

	@Column(name = "hora_desde")
	private LocalTime horaDesde;

	@Column(name = "hora_hasta")
	private LocalTime horaHasta;

	@Column(name = "vigencia_desde")
	private LocalDate vigenciaDesde;

	@Column(name = "vigencia_hasta")
	private LocalDate vigenciaHasta;

	@Column(nullable = false, length = 200)
	private String motivo;

	@Column(name = "creado_en", nullable = false, updatable = false)
	private Instant creadoEn;

	protected Bloqueo() {
		// JPA
	}

	public static Bloqueo puntual(Complejo complejo, Cancha cancha, LocalDateTime desde, LocalDateTime hasta, String motivo) {
		Bloqueo bloqueo = new Bloqueo();
		bloqueo.complejo = complejo;
		bloqueo.cancha = cancha;
		bloqueo.tipo = TipoBloqueo.PUNTUAL;
		bloqueo.desde = desde;
		bloqueo.hasta = hasta;
		bloqueo.motivo = motivo;
		bloqueo.creadoEn = Instant.now();
		return bloqueo;
	}

	public static Bloqueo recurrente(Complejo complejo, Cancha cancha, DayOfWeek diaSemana,
			LocalTime horaDesde, LocalTime horaHasta, LocalDate vigenciaDesde, LocalDate vigenciaHasta, String motivo) {
		Bloqueo bloqueo = new Bloqueo();
		bloqueo.complejo = complejo;
		bloqueo.cancha = cancha;
		bloqueo.tipo = TipoBloqueo.RECURRENTE;
		bloqueo.diaSemana = diaSemana;
		bloqueo.horaDesde = horaDesde;
		bloqueo.horaHasta = horaHasta;
		bloqueo.vigenciaDesde = vigenciaDesde;
		bloqueo.vigenciaHasta = vigenciaHasta;
		bloqueo.motivo = motivo;
		bloqueo.creadoEn = Instant.now();
		return bloqueo;
	}

	@Override
	public Long getId() {
		return id;
	}

	public Complejo getComplejo() {
		return complejo;
	}

	public Cancha getCancha() {
		return cancha;
	}

	public TipoBloqueo getTipo() {
		return tipo;
	}

	public LocalDateTime getDesde() {
		return desde;
	}

	public LocalDateTime getHasta() {
		return hasta;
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

	public LocalDate getVigenciaDesde() {
		return vigenciaDesde;
	}

	public LocalDate getVigenciaHasta() {
		return vigenciaHasta;
	}

	public String getMotivo() {
		return motivo;
	}

	public Instant getCreadoEn() {
		return creadoEn;
	}
}
