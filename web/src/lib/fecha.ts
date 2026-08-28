/**
 * Utilidades de fecha propias de la web (no van en packages/core porque construyen la fecha
 * "de hoy" con el reloj del navegador, algo que solo tiene sentido para pintar la tira de días;
 * la validez real de una fecha la decide siempre el backend). Sin `Intl`, igual que en core.
 */

const DIAS_SEMANA_ABREVIADOS = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb']
const MESES_ABREVIADOS = [
  'ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic',
]

/** Ventana de días que muestra la tira, alineada al valor por defecto de "diasAnticipacion" (PLAN.md sección 3). */
export const DIAS_VENTANA_TIRA = 14

export function formatearFechaISO(fecha: Date): string {
  const anio = fecha.getFullYear()
  const mes = String(fecha.getMonth() + 1).padStart(2, '0')
  const dia = String(fecha.getDate()).padStart(2, '0')
  return `${anio}-${mes}-${dia}`
}

export function hoyISO(): string {
  return formatearFechaISO(new Date())
}

function aDate(fechaIso: string): Date {
  const [anio, mes, dia] = fechaIso.split('-').map(Number)
  return new Date(anio, mes - 1, dia)
}

export function sumarDias(fechaIso: string, dias: number): string {
  const fecha = aDate(fechaIso)
  fecha.setDate(fecha.getDate() + dias)
  return formatearFechaISO(fecha)
}

export function diaDelMes(fechaIso: string): number {
  return Number(fechaIso.split('-')[2])
}

export function etiquetaDiaSemana(fechaIso: string): string {
  return DIAS_SEMANA_ABREVIADOS[aDate(fechaIso).getDay()]
}

/** Ej. "Vie 10 mar". */
export function formatearFechaLarga(fechaIso: string): string {
  const dia = diaDelMes(fechaIso)
  const mes = Number(fechaIso.split('-')[1]) - 1
  return `${etiquetaDiaSemana(fechaIso)} ${dia} ${MESES_ABREVIADOS[mes]}`
}

export function generarDiasTira(fechaBase: string, cantidad: number): string[] {
  return Array.from({ length: cantidad }, (_, i) => sumarDias(fechaBase, i))
}
