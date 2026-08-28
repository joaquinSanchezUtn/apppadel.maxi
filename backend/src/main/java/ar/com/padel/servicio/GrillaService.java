package ar.com.padel.servicio;

import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.EstadoReserva;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.dominio.Turno;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.repositorio.ComplejoRepository;
import ar.com.padel.repositorio.ReservaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import ar.com.padel.seguridad.SesionActual;
import ar.com.padel.servicio.excepcion.ComplejoNoEncontradoException;
import ar.com.padel.servicio.excepcion.FechaFueraDeRangoException;
import ar.com.padel.web.dto.EstadoTurnoPublico;
import ar.com.padel.web.dto.GrillaCanchaDto;
import ar.com.padel.web.dto.GrillaResponse;
import ar.com.padel.web.dto.GrillaTurnoDto;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Arma la grilla pública de un complejo para un día: canchas x turnos, con el estado que ve el
 * jugador (LIBRE/OCUPADO/BLOQUEADO/PASADO). Es de solo lectura y pensada para permitAll
 * ("la grilla se ve sin login", PLAN.md sección 6).
 */
@Service
@Transactional(readOnly = true)
public class GrillaService {

	private final ComplejoRepository complejoRepository;
	private final CanchaRepository canchaRepository;
	private final TurnoRepository turnoRepository;
	private final ReservaRepository reservaRepository;
	private final Clock reloj;
	private final SesionActual sesionActual;

	public GrillaService(ComplejoRepository complejoRepository, CanchaRepository canchaRepository,
			TurnoRepository turnoRepository, ReservaRepository reservaRepository, Clock reloj,
			SesionActual sesionActual) {
		this.complejoRepository = complejoRepository;
		this.canchaRepository = canchaRepository;
		this.turnoRepository = turnoRepository;
		this.reservaRepository = reservaRepository;
		this.reloj = reloj;
		this.sesionActual = sesionActual;
	}

	/**
	 * @throws ComplejoNoEncontradoException si el slug no existe (404)
	 * @throws FechaFueraDeRangoException si la fecha es anterior a hoy o excede los días de
	 *         anticipación del complejo (400)
	 */
	public GrillaResponse obtenerGrilla(String slug, LocalDate fecha) {
		Complejo complejo = complejoRepository.findBySlug(slug)
				.orElseThrow(() -> new ComplejoNoEncontradoException(slug));

		LocalDate hoy = LocalDate.now(reloj);
		LocalDate maxima = hoy.plusDays(complejo.getDiasAnticipacion());
		if (fecha.isBefore(hoy) || fecha.isAfter(maxima)) {
			throw new FechaFueraDeRangoException(fecha, hoy, maxima);
		}

		LocalDateTime ahora = LocalDateTime.now(reloj);
		LocalDateTime desde = fecha.atStartOfDay();
		LocalDateTime hasta = fecha.plusDays(1).atStartOfDay();

		List<Cancha> canchas = canchaRepository.findByComplejoIdAndActivaTrueOrderByIdAsc(complejo.getId());
		List<Turno> turnos = turnoRepository.buscarGrilla(complejo.getId(), desde, hasta);

		Map<Long, List<Turno>> turnosPorCancha = turnos.stream()
				.collect(Collectors.groupingBy(t -> t.getCancha().getId()));
		Map<Long, Long> jugadorPorTurnoOcupado = jugadorPorTurnoOcupado(turnos);
		Optional<Long> jugadorActual = sesionActual.jugadorId();

		List<GrillaCanchaDto> canchasDto = canchas.stream()
				.map(cancha -> new GrillaCanchaDto(
						cancha.getId(),
						cancha.getNombre(),
						cancha.isTechada(),
						turnosPorCancha.getOrDefault(cancha.getId(), List.of()).stream()
								.map(turno -> aDto(turno, ahora, jugadorPorTurnoOcupado, jugadorActual))
								.toList()))
				.toList();

		return new GrillaResponse(complejo.getSlug(), complejo.getNombre(), fecha, canchasDto);
	}

	/** Jugador dueño de la reserva activa, por id de turno, solo para los turnos RESERVADO del día. */
	private Map<Long, Long> jugadorPorTurnoOcupado(List<Turno> turnos) {
		List<Long> idsOcupados = turnos.stream()
				.filter(t -> t.getEstado() == EstadoTurno.RESERVADO)
				.map(Turno::getId)
				.toList();
		if (idsOcupados.isEmpty()) {
			return Map.of();
		}
		return reservaRepository.findByTurno_IdInAndEstado(idsOcupados, EstadoReserva.CONFIRMADA).stream()
				.collect(Collectors.toMap(r -> r.getTurno().getId(), r -> r.getJugador().getId()));
	}

	private GrillaTurnoDto aDto(Turno turno, LocalDateTime ahora, Map<Long, Long> jugadorPorTurnoOcupado,
			Optional<Long> jugadorActual) {
		EstadoTurnoPublico estado = estadoPublico(turno, ahora);
		boolean esDeLaSesionActual = estado == EstadoTurnoPublico.OCUPADO
				&& jugadorActual.isPresent()
				&& jugadorActual.get().equals(jugadorPorTurnoOcupado.get(turno.getId()));
		return new GrillaTurnoDto(turno.getId(), turno.getInicio(), turno.getFin(), estado, turno.getPrecio(),
				esDeLaSesionActual);
	}

	/**
	 * PASADO pisa cualquier otro estado: un turno que ya empezó no es accionable para el jugador,
	 * sin importar si en la base seguía LIBRE, RESERVADO o BLOQUEADO (criterio 2 del test fuerte:
	 * "la grilla refleja... turnos pasados").
	 */
	private EstadoTurnoPublico estadoPublico(Turno turno, LocalDateTime ahora) {
		if (turno.getInicio().isBefore(ahora)) {
			return EstadoTurnoPublico.PASADO;
		}
		return switch (turno.getEstado()) {
			case LIBRE -> EstadoTurnoPublico.LIBRE;
			case RESERVADO -> EstadoTurnoPublico.OCUPADO;
			case BLOQUEADO -> EstadoTurnoPublico.BLOQUEADO;
		};
	}
}
