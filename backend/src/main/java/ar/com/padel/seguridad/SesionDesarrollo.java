package ar.com.padel.seguridad;

import ar.com.padel.dominio.Jugador;
import ar.com.padel.repositorio.JugadorRepository;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Perfil "dev": simula estar logueado como el jugador de prueba "jugador-dev" (ver
 * {@code seed/complejos-dev.json} y el runner de seed), sin pasar por el login de Google.
 * Resuelve el id en cada llamada (no lo cachea): al arrancar la app el seed corre después
 * de que este bean ya existe, así que cachear el id en el constructor podría fallar.
 */
@Component
@Profile("dev")
public class SesionDesarrollo implements SesionActual {

	public static final String GOOGLE_SUB_JUGADOR_DEV = "jugador-dev";

	private final JugadorRepository jugadorRepository;

	public SesionDesarrollo(JugadorRepository jugadorRepository) {
		this.jugadorRepository = jugadorRepository;
	}

	@Override
	public Optional<Long> jugadorId() {
		return jugadorRepository.findByGoogleSub(GOOGLE_SUB_JUGADOR_DEV).map(Jugador::getId);
	}
}
