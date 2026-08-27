package ar.com.padel.repositorio;

import ar.com.padel.dominio.EstadoReserva;
import ar.com.padel.dominio.Reserva;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

	long countByTurnoId(Long turnoId);

	long countByTurnoIdAndEstado(Long turnoId, EstadoReserva estado);

	/** Cancela solo si seguía CONFIRMADA (evita cancelar dos veces o pisar una ya cancelada). */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
			update Reserva r
			   set r.estado = ar.com.padel.dominio.EstadoReserva.CANCELADA,
			       r.canceladaEn = :canceladaEn
			 where r.id = :id
			   and r.estado = ar.com.padel.dominio.EstadoReserva.CONFIRMADA
			""")
	int cancelarSiConfirmada(@Param("id") Long id, @Param("canceladaEn") Instant canceladaEn);
}
