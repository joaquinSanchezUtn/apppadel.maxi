package ar.com.padel.repositorio;

import ar.com.padel.dominio.Cancha;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CanchaRepository extends JpaRepository<Cancha, Long> {

	/** Canchas activas de complejos activos: son las candidatas a generación de turnos. */
	List<Cancha> findAllByActivaTrueAndComplejo_ActivoTrue();

	/** Canchas activas de un complejo, para armar la grilla (orden estable por id de creación). */
	List<Cancha> findByComplejoIdAndActivaTrueOrderByIdAsc(Long complejoId);
}
