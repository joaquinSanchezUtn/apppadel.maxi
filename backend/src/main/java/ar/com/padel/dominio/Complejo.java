package ar.com.padel.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Complejo de pádel: agrupa canchas y define horario general y duración de turno. */
@Entity
@Table(name = "complejo")
public class Complejo extends EntidadBase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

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

	// El esquema declara SMALLINT: sin esto, Hibernate valida contra INTEGER y falla el arranque.
	@JdbcTypeCode(SqlTypes.SMALLINT)
	@Column(name = "duracion_turno_min", nullable = false)
	private Integer duracionTurnoMin;

	@Column(nullable = false)
	private boolean activo = true;

	@Column(name = "creado_en", nullable = false, updatable = false)
	private Instant creadoEn;

	protected Complejo() {
		// JPA
	}

	public Complejo(String nombre, String direccion, String zona, String telefono,
			LocalTime horaApertura, LocalTime horaCierre, Integer duracionTurnoMin) {
		this.nombre = nombre;
		this.direccion = direccion;
		this.zona = zona;
		this.telefono = telefono;
		this.horaApertura = horaApertura;
		this.horaCierre = horaCierre;
		this.duracionTurnoMin = duracionTurnoMin;
		this.activo = true;
		this.creadoEn = Instant.now();
	}

	@Override
	public Long getId() {
		return id;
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

	public Integer getDuracionTurnoMin() {
		return duracionTurnoMin;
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
