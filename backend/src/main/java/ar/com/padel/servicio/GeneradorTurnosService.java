package ar.com.padel.servicio;

import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.dominio.PrecioFranja;
import ar.com.padel.dominio.Turno;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.repositorio.PrecioFranjaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import ar.com.padel.servicio.excepcion.FranjaPrecioInexistenteException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Genera turnos materializados por adelantado, por cancha, según el horario y la duración
 * de su complejo. Ver especificación del arquitecto (sección 3) para el detalle de los casos borde.
 */
@Service
public class GeneradorTurnosService {

	private static final int TAMANIO_LOTE = 500;

	private final CanchaRepository canchaRepository;
	private final PrecioFranjaRepository precioFranjaRepository;
	private final TurnoRepository turnoRepository;

	public GeneradorTurnosService(CanchaRepository canchaRepository, PrecioFranjaRepository precioFranjaRepository,
			TurnoRepository turnoRepository) {
		this.canchaRepository = canchaRepository;
		this.precioFranjaRepository = precioFranjaRepository;
		this.turnoRepository = turnoRepository;
	}

	/**
	 * Genera turnos LIBRE para una cancha en {@code [desde, desde + dias)}. Es idempotente:
	 * correrlo dos veces sobre el mismo rango no crea duplicados (se apoya en el Set de inicios
	 * existentes y, como respaldo ante corridas paralelas, en {@code uk_turno_cancha_inicio}).
	 * Nunca hace UPDATE ni DELETE: un turno ya RESERVADO o BLOQUEADO no se toca.
	 */
	@Transactional
	public ResultadoGeneracion generar(Long canchaId, LocalDate desde, int dias) {
		Cancha cancha = canchaRepository.findById(canchaId)
				.orElseThrow(() -> new NoSuchElementException("Cancha no encontrada: " + canchaId));
		Complejo complejo = cancha.getComplejo();

		if (!cancha.isActiva() || !complejo.isActivo()) {
			return new ResultadoGeneracion(0, 0);
		}

		LocalTime horaApertura = complejo.getHoraApertura();
		LocalTime horaCierre = complejo.getHoraCierre();
		if (!horaCierre.isAfter(horaApertura)) {
			// El CHECK de la base ya lo impide; esta validación es defensiva y da un mensaje más claro.
			throw new IllegalStateException(
					"Horario que cruza la medianoche no soportado en v0 (cancha " + canchaId + ")");
		}
		int duracion = complejo.getDuracionTurnoMin();

		List<PrecioFranja> franjas = precioFranjaRepository.findByCanchaId(canchaId);

		LocalDateTime rangoDesde = desde.atStartOfDay();
		LocalDateTime rangoHasta = desde.plusDays(dias).atStartOfDay();
		Set<LocalDateTime> existentes = new HashSet<>(
				turnoRepository.buscarIniciosEnRango(canchaId, rangoDesde, rangoHasta));

		List<Turno> nuevos = new ArrayList<>();
		int salteados = 0;

		for (int i = 0; i < dias; i++) {
			LocalDate fecha = desde.plusDays(i);
			LocalDateTime cursor = fecha.atTime(horaApertura);
			LocalDateTime limite = fecha.atTime(horaCierre);

			while (!cursor.plusMinutes(duracion).isAfter(limite)) {
				if (existentes.contains(cursor)) {
					salteados++;
				} else {
					BigDecimal precio = precioPara(franjas, canchaId, fecha.getDayOfWeek(), cursor.toLocalTime());
					nuevos.add(new Turno(cancha, complejo, cursor, cursor.plusMinutes(duracion), EstadoTurno.LIBRE, precio));
				}
				cursor = cursor.plusMinutes(duracion);
			}
		}

		for (int i = 0; i < nuevos.size(); i += TAMANIO_LOTE) {
			turnoRepository.saveAll(nuevos.subList(i, Math.min(i + TAMANIO_LOTE, nuevos.size())));
		}

		return new ResultadoGeneracion(nuevos.size(), salteados);
	}

	/**
	 * Precio vigente para un día y hora dados. Si dos franjas se solapan, gana la de hora_desde
	 * mayor (la más específica). Si ninguna franja cubre el horario: falla ruidoso (decisión (b)
	 * del arquitecto, pendiente de confirmar el fallback con precio_base).
	 */
	private BigDecimal precioPara(List<PrecioFranja> franjas, Long canchaId, DayOfWeek dia, LocalTime hora) {
		return franjas.stream()
				.filter(franja -> franja.getDiaSemana() == dia)
				.filter(franja -> !hora.isBefore(franja.getHoraDesde()) && hora.isBefore(franja.getHoraHasta()))
				.max(Comparator.comparing(PrecioFranja::getHoraDesde))
				.map(PrecioFranja::getPrecio)
				.orElseThrow(() -> new FranjaPrecioInexistenteException(canchaId, dia, hora));
	}
}
