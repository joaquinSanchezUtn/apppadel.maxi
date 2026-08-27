package ar.com.padel.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Jugador identificado por su cuenta de Google. El rol (jugador/admin) lo da la tabla Administrador. */
@Entity
@Table(name = "jugador")
public class Jugador extends EntidadBase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "google_sub", nullable = false, length = 64)
	private String googleSub;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Column(nullable = false, length = 180)
	private String email;

	@Column(length = 30)
	private String telefono;

	// Se usa recién en v1 (penalizaciones).
	@Column(nullable = false)
	private int strikes = 0;

	@Column(name = "creado_en", nullable = false, updatable = false)
	private Instant creadoEn;

	protected Jugador() {
		// JPA
	}

	public Jugador(String googleSub, String nombre, String email, String telefono) {
		this.googleSub = googleSub;
		this.nombre = nombre;
		this.email = email;
		this.telefono = telefono;
		this.strikes = 0;
		this.creadoEn = Instant.now();
	}

	@Override
	public Long getId() {
		return id;
	}

	public String getGoogleSub() {
		return googleSub;
	}

	public String getNombre() {
		return nombre;
	}

	public String getEmail() {
		return email;
	}

	public String getTelefono() {
		return telefono;
	}

	public int getStrikes() {
		return strikes;
	}

	public Instant getCreadoEn() {
		return creadoEn;
	}
}
