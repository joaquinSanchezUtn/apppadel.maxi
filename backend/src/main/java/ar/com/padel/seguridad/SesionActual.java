package ar.com.padel.seguridad;

import java.util.Optional;

/**
 * Abstrae "quién es el usuario actual" sin acoplar el resto del código al mecanismo de login.
 * Hasta el Paso 2 (login con Google) no hay autenticación real: {@link SesionAnonima} es la
 * implementación por defecto y {@link SesionDesarrollo} permite probar como jugador logueado
 * en el perfil "dev" sin pasar por Google.
 */
public interface SesionActual {

	/** Id del jugador logueado, o vacío si no hay sesión (anónimo). */
	Optional<Long> jugadorId();
}
