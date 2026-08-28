/**
 * Tipos de la pantalla 2 (grilla del complejo). Espejan a mano el contrato de
 * `GET /complejos/{slug}/grilla?fecha=` (ver backend `GrillaResponse`/`GrillaCanchaDto`/
 * `GrillaTurnoDto`/`EstadoTurnoPublico`) porque ese endpoint todavía no está en
 * `docs/api/openapi.json` (se exporta corriendo el backend). Cuando se regenere el contrato con
 * `npm run api:export && npm run api:generate:ts`, estos tipos se reemplazan por los de `./api.d.ts`.
 */

/** Estado de un turno tal como lo decide el backend. PASADO pisa a cualquier otro estado. */
export type EstadoTurnoBackend = 'LIBRE' | 'OCUPADO' | 'BLOQUEADO' | 'PASADO'

export type GrillaTurno = {
  turnoId: number
  /** Fecha y hora completas sin zona, ej. "2026-03-10T08:00:00" (LocalDateTime del backend). */
  inicio: string
  fin: string
  estado: EstadoTurnoBackend
  precio: number
  /** true si el turno OCUPADO es la reserva del jugador de la sesión actual. */
  esDeLaSesionActual: boolean
}

export type GrillaCancha = {
  canchaId: number
  nombre: string
  techada: boolean
  turnos: GrillaTurno[]
}

export type GrillaResponse = {
  complejoSlug: string
  complejoNombre: string
  /** Fecha consultada, formato "YYYY-MM-DD". */
  fecha: string
  canchas: GrillaCancha[]
}

/**
 * Estado visual de un turno en pantalla: no es 1 a 1 con `EstadoTurnoBackend` porque suma la
 * selección del jugador y separa "ocupado por mí" de "ocupado por otro" (DISENO.md sección 6).
 */
export type EstadoVisualTurno =
  | 'libre'
  | 'seleccionado'
  | 'tuReserva'
  | 'ocupado'
  | 'bloqueado'
  | 'pasado'

/** Resumen de la selección actual, insumo de BotonReservar y de la pantalla Próximamente. */
export type ResumenSeleccion = {
  canchaId: number
  canchaNombre: string
  turnoId: number
  inicio: string
  fin: string
  precio: number
}

/** Motivo por el que falló la consulta de la grilla, ya traducido de la respuesta del backend. */
export type ErrorGrilla =
  | { tipo: 'complejoNoEncontrado' }
  | { tipo: 'fechaFueraDeRango'; minima: string | null; maxima: string | null }
  | { tipo: 'desconocido' }

export type EstadoCargaGrilla = 'cargando' | 'error' | 'listo'

/** Estado canónico de la pantalla de grilla: lo mínimo que hace falta para derivar todo lo demás. */
export type EstadoGrilla = {
  estado: EstadoCargaGrilla
  grilla: GrillaResponse | null
  error: ErrorGrilla | null
  turnoSeleccionadoId: number | null
}

/** Valores calculados a partir de EstadoGrilla aplicando las reglas de comportamiento. */
export type DerivadosGrilla = {
  /** Cancha activa (elegida por el jugador o por defecto). null si el complejo no tiene canchas. */
  canchaActivaId: number | null
  canchas: GrillaCancha[]
  /** Turnos de la cancha activa, en el orden que llegan del backend. */
  turnosVisibles: GrillaTurno[]
  hayTurnosLibres: boolean
  resumenSeleccion: ResumenSeleccion | null
}

/** Acciones que expone useGrilla para que la vista dispare cambios de estado. */
export type AccionesGrilla = {
  /** Selecciona un turno libre; si ya estaba seleccionado, lo deselecciona (alterna). */
  seleccionarTurno: (turnoId: number) => void
  limpiarSeleccion: () => void
  /** Reintenta la consulta a la API después de un error. */
  reintentar: () => void
}
