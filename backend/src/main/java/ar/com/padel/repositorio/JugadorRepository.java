package ar.com.padel.repositorio;

import ar.com.padel.dominio.Jugador;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {

	Optional<Jugador> findByGoogleSub(String googleSub);
}
