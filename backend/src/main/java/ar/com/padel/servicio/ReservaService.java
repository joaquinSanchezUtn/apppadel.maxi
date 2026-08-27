package ar.com.padel.servicio;

import ar.com.padel.config.PadelProperties;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.dominio.Jugador;
import ar.com.padel.dominio.Reserva;
import ar.com.padel.dominio.Turno;
import ar.com.padel.repositorio.JugadorRepository;
import ar.com.padel.repositorio.ReservaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import ar.com.padel.servicio.excepcion.ReservaInvalidaException;
import ar.com.padel.servicio.excepcion.ReservaNoEncontradaException;
import ar.com.padel.servicio.excepcion.TurnoBloqueadoException;
import ar.com.padel.servicio.excepcion.TurnoNoDisponibleException;
import ar.com.padel.servicio.excepcion.TurnoNoEncontradoException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Flujo transaccional de reserva. El camino primario para evitar la doble reserva es el UPDATE
 * atómico de {@link TurnoRepository#reservarSiLibre}, nunca un read-then-write con JPA: eso
 * dejaría una ventana entre lectura y flush y convertiría cada colisión en OptimisticLockException.
 */
@Service
public class ReservaService {

	private final TurnoRepository turnoRepository;
	private final ReservaRepository reservaRepository;
	private final JugadorRepository jugadorRepository;
	private final PadelProperties propiedades;

	public ReservaService(TurnoRepository turnoRepository, ReservaRepository reservaRepository,
			JugadorRepository jugadorRepository, PadelProperties propiedades) {
		this.turnoRepository = turnoRepository;
		this.reservaRepository = reservaRepository;
		this.jugadorRepository = jugadorRepository;
		this.propiedades = propiedades;
	}

	/**
	 * Crea una reserva CONFIRMADA para el turno indicado, o lanza:
	 * {@link TurnoNoEncontradoException} (404), {@link ReservaInvalidaException} (422),
	 * {@link TurnoBloqueadoException} o {@link TurnoNoDisponibleException} (409).
	 */
	@Transactional
	public Reserva crear(Long turnoId, Long jugadorId) {
		Turno turno = turnoRepository.findById(turnoId)
				.orElseThrow(() -> new TurnoNoEncontradoException(turnoId));

		validarVentanaYEstadoDeNegocio(turno);

		// Red 1, la primaria: UPDATE atómico por PK. Si afecta 0 filas, alguien más ganó la carrera.
		int filas = turnoRepository.reservarSiLibre(turnoId);
		if (filas == 0) {
			throw new TurnoNoDisponibleException(turnoId);
		}

		Jugador jugador = jugadorRepository.getReferenceById(jugadorId);
		Reserva reserva = new Reserva(turno, jugador, turno.getPrecio());
		try {
			// flush explícito: si uk_reserva_turno_activa saltara igual, se traduce a 409 acá
			// y no en el commit, donde ya no se puede convertir en una respuesta limpia.
			return reservaRepository.saveAndFlush(reserva);
		} catch (DataIntegrityViolationException excepcionIntegridad) {
			throw new TurnoNoDisponibleException(turnoId, excepcionIntegridad);
		}
	}

	/**
	 * Cancela una reserva CONFIRMADA y libera el turno. El invariante se define en el Paso 0
	 * aunque el endpoint HTTP se exponga recién en el Paso 4.
	 */
	@Transactional
	public void cancelar(Long reservaId) {
		Reserva reserva = reservaRepository.findById(reservaId)
				.orElseThrow(() -> new ReservaNoEncontradaException(reservaId));
		Long turnoId = reserva.getTurno().getId();

		int filasReserva = reservaRepository.cancelarSiConfirmada(reservaId, Instant.now());
		if (filasReserva == 0) {
			throw new ReservaInvalidaException("La reserva " + reservaId + " no está confirmada");
		}
		// La columna "activa" pasa a NULL sola (columna generada); el turno vuelve a ser reservable.
		turnoRepository.liberarSiReservado(turnoId);
	}

	private void validarVentanaYEstadoDeNegocio(Turno turno) {
		LocalDateTime ahora = LocalDateTime.now(ZoneId.of(propiedades.zona()));
		int anticipacionMinima = propiedades.reserva().anticipacionMinimaMin();
		if (!turno.getInicio().isAfter(ahora.plusMinutes(anticipacionMinima))) {
			throw new ReservaInvalidaException(
					"El turno debe reservarse con al menos " + anticipacionMinima + " minutos de anticipación");
		}

		LocalDate hoy = ahora.toLocalDate();
		int diasMaximos = propiedades.reserva().diasMaximos();
		if (turno.getInicio().toLocalDate().isAfter(hoy.plusDays(diasMaximos))) {
			throw new ReservaInvalidaException(
					"El turno excede el máximo de " + diasMaximos + " días de anticipación");
		}

		if (!turno.getCancha().isActiva()) {
			throw new ReservaInvalidaException("La cancha del turno " + turno.getId() + " no está activa");
		}

		if (turno.getEstado() == EstadoTurno.BLOQUEADO) {
			throw new TurnoBloqueadoException(turno.getId());
		}
	}
}
