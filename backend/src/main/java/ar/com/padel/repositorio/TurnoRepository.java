package ar.com.padel.repositorio;

import ar.com.padel.dominio.Turno;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TurnoRepository extends JpaRepository<Turno, Long> {

	/** Inicios ya existentes en el rango, para que la generación sea idempotente sin traer entidades completas. */
	@Query("select t.inicio from Turno t where t.cancha.id = :canchaId and t.inicio >= :desde and t.inicio < :hasta")
	List<LocalDateTime> buscarIniciosEnRango(
			@Param("canchaId") Long canchaId,
			@Param("desde") LocalDateTime desde,
			@Param("hasta") LocalDateTime hasta);

	long countByCanchaId(Long canchaId);

	List<Turno> findByCanchaIdOrderByInicioAsc(Long canchaId);

	Optional<Turno> findByCanchaIdAndInicio(Long canchaId, LocalDateTime inicio);

	/**
	 * Turnos de un complejo para armar la grilla de un día: el filtro es por {@code inicio}
	 * (el turno "pertenece" al día en que empieza, aunque {@code fin} caiga al día siguiente).
	 * join fetch de cancha para no pagar un N+1 al armar el DTO por cancha.
	 */
	@Query("""
			select t from Turno t join fetch t.cancha c
			 where t.complejo.id = :complejoId
			   and t.inicio >= :desde
			   and t.inicio <  :hasta
			 order by c.id asc, t.inicio asc
			""")
	List<Turno> buscarGrilla(
			@Param("complejoId") Long complejoId,
			@Param("desde") LocalDateTime desde,
			@Param("hasta") LocalDateTime hasta);

	/**
	 * Anti doble reserva, red 1: UPDATE atómico por PK. Si devuelve 0, el turno ya no estaba LIBRE
	 * y no hay que crear ninguna reserva. clearAutomatically es obligatorio: sin eso, el Turno que
	 * quedó en el persistence context sigue diciendo LIBRE. t.version se incrementa a mano porque
	 * el bulk update no dispara el mecanismo de @Version por sí solo.
	 */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
			update Turno t
			   set t.estado = ar.com.padel.dominio.EstadoTurno.RESERVADO,
			       t.version = t.version + 1
			 where t.id = :id
			   and t.estado = ar.com.padel.dominio.EstadoTurno.LIBRE
			""")
	int reservarSiLibre(@Param("id") Long id);

	/** Invariante de cancelación: libera el turno solo si seguía RESERVADO. */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
			update Turno t
			   set t.estado = ar.com.padel.dominio.EstadoTurno.LIBRE,
			       t.version = t.version + 1
			 where t.id = :id
			   and t.estado = ar.com.padel.dominio.EstadoTurno.RESERVADO
			""")
	int liberarSiReservado(@Param("id") Long id);
}
