/**
 * Reglas de comportamiento de la pantalla 2 (grilla). Son funciones puras: no dependen de React
 * ni de la red, para poder testearlas con Vitest acá y con JUnit en desktop con los mismos
 * nombres. Todo lo que decide "pasado"/"reservable"/precio ya lo resolvió el backend
 * (`EstadoTurnoBackend`); estas reglas solo interpretan esa respuesta para la vista.
 */
import type { EstadoVisualTurno, GrillaCancha, GrillaTurno, ResumenSeleccion } from './tipos'

/**
 * Regla 1: elige la cancha activa. Si `canchaIdPedida` existe entre las canchas, se respeta;
 * si no hay pedido (o pide una cancha inexistente), se elige la primera con turnos libres y,
 * si ninguna tiene, la primera cancha. null si el complejo no tiene canchas.
 */
export function elegirCanchaActiva(
  canchas: GrillaCancha[],
  canchaIdPedida: number | null,
): number | null {
  if (canchas.length === 0) {
    return null
  }
  if (canchaIdPedida != null && canchas.some((cancha) => cancha.canchaId === canchaIdPedida)) {
    return canchaIdPedida
  }
  const conLibres = canchas.find((cancha) => contarTurnosLibres(cancha) > 0)
  return (conLibres ?? canchas[0]).canchaId
}

/** Regla 2: cuenta los turnos LIBRE de una cancha, para el rótulo de ChipsCanchas. */
export function contarTurnosLibres(cancha: GrillaCancha): number {
  return cancha.turnos.filter((turno) => turno.estado === 'LIBRE').length
}

/** Regla 3: turnos de la cancha activa, en el orden que llegan del backend. */
export function turnosVisiblesDeCancha(
  canchas: GrillaCancha[],
  canchaActivaId: number | null,
): GrillaTurno[] {
  if (canchaActivaId == null) {
    return []
  }
  return canchas.find((cancha) => cancha.canchaId === canchaActivaId)?.turnos ?? []
}

/**
 * Regla 4: estado visual de un turno (DISENO.md sección 6, tabla de ListaTurnos). PASADO pisa
 * cualquier otra condición, igual que en el backend.
 */
export function estadoVisualDeTurno(
  turno: GrillaTurno,
  turnoSeleccionadoId: number | null,
): EstadoVisualTurno {
  if (turno.estado === 'PASADO') {
    return 'pasado'
  }
  if (turno.estado === 'BLOQUEADO') {
    return 'bloqueado'
  }
  if (turno.estado === 'OCUPADO') {
    return turno.esDeLaSesionActual ? 'tuReserva' : 'ocupado'
  }
  return turno.turnoId === turnoSeleccionadoId ? 'seleccionado' : 'libre'
}

/** Regla 5: solo un turno LIBRE puede seleccionarse o deseleccionarse. */
export function puedeSeleccionarseTurno(turno: GrillaTurno): boolean {
  return turno.estado === 'LIBRE'
}

/**
 * Regla 6: alterna la selección de un turno. Tocar el turno ya seleccionado lo deselecciona;
 * tocar otro turno libre reemplaza la selección (solo hay uno seleccionable a la vez, porque
 * BotonReservar muestra un solo turno); tocar un turno no accionable no cambia nada.
 */
export function alternarSeleccionDeTurno(
  turnoSeleccionadoId: number | null,
  turnoTocado: GrillaTurno,
): number | null {
  if (!puedeSeleccionarseTurno(turnoTocado)) {
    return turnoSeleccionadoId
  }
  return turnoSeleccionadoId === turnoTocado.turnoId ? null : turnoTocado.turnoId
}

/** Regla 7: hay al menos un turno libre en la lista (para decidir mostrar EstadoVacio). */
export function hayTurnosLibres(turnos: GrillaTurno[]): boolean {
  return turnos.some((turno) => turno.estado === 'LIBRE')
}

/**
 * Regla 8: arma el resumen de la selección actual (cancha + turno) para BotonReservar y para
 * la pantalla Próximamente. null si no hay selección o si el turno seleccionado ya no está
 * libre (por ejemplo, se lo reservó otra persona mientras el jugador miraba la grilla).
 */
export function resumenDeSeleccion(
  canchas: GrillaCancha[],
  canchaActivaId: number | null,
  turnoSeleccionadoId: number | null,
): ResumenSeleccion | null {
  if (canchaActivaId == null || turnoSeleccionadoId == null) {
    return null
  }
  const cancha = canchas.find((c) => c.canchaId === canchaActivaId)
  const turno = cancha?.turnos.find((t) => t.turnoId === turnoSeleccionadoId)
  if (!cancha || !turno || !puedeSeleccionarseTurno(turno)) {
    return null
  }
  return {
    canchaId: cancha.canchaId,
    canchaNombre: cancha.nombre,
    turnoId: turno.turnoId,
    inicio: turno.inicio,
    fin: turno.fin,
    precio: turno.precio,
  }
}
