package ar.com.padel.seguridad;

import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Sin login todavía (Paso 2): nunca hay un jugador actual. */
@Component
@Profile("!dev")
public class SesionAnonima implements SesionActual {

	@Override
	public Optional<Long> jugadorId() {
		return Optional.empty();
	}
}
