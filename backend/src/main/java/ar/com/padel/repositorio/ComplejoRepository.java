package ar.com.padel.repositorio;

import ar.com.padel.dominio.Complejo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplejoRepository extends JpaRepository<Complejo, Long> {

	/** La grilla se busca por slug (URL pública), nunca por id. */
	Optional<Complejo> findBySlug(String slug);
}
