/**
 * Formateadores de la grilla. Sin `Intl`: React Native con Hermes no siempre trae el paquete
 * de `Intl` completo, y así el mismo algoritmo se traduce línea por línea al JUnit de desktop.
 */
import type { EstadoVisualTurno } from './tipos'

/**
 * Formatea un precio en pesos sin decimales, con punto como separador de miles (es-AR),
 * ej. `formatearPrecio(15000)` → "$ 15.000". Redondea si llegan centavos.
 */
export function formatearPrecio(precio: number): string {
  const entero = Math.round(precio)
  const signo = entero < 0 ? '-' : ''
  const digitos = Math.abs(entero).toString()
  let agrupado = ''
  for (let i = 0; i < digitos.length; i++) {
    const posicionDesdeElFinal = digitos.length - i
    agrupado += digitos[i]
    const quedanMasDigitos = posicionDesdeElFinal > 1
    if (quedanMasDigitos && posicionDesdeElFinal % 3 === 1) {
      agrupado += '.'
    }
  }
  return `${signo}$ ${agrupado}`
}

/**
 * Extrae la hora "HH:mm" de una fecha y hora ISO sin zona (la que manda el backend),
 * ej. `formatearHora("2026-03-10T08:00:00")` → "08:00".
 */
export function formatearHora(fechaHoraIso: string): string {
  const separador = fechaHoraIso.indexOf('T')
  if (separador === -1) {
    throw new Error(`formatearHora: fecha y hora inválida "${fechaHoraIso}"`)
  }
  return fechaHoraIso.slice(separador + 1, separador + 6)
}

/** Rango legible de dos horas ISO, ej. "08:00 a 09:30". */
export function formatearRangoHorario(inicioIso: string, finIso: string): string {
  return `${formatearHora(inicioIso)} a ${formatearHora(finIso)}`
}

/**
 * Etiqueta del estado visual para el lado derecho de la fila (DISENO.md sección 6). Los estados
 * que muestran precio en vez de texto ('libre', 'seleccionado', 'pasado') devuelven null.
 */
export function etiquetaEstado(estado: EstadoVisualTurno): string | null {
  switch (estado) {
    case 'tuReserva':
      return 'Tu reserva'
    case 'ocupado':
      return 'Ocupado'
    case 'bloqueado':
      return 'Bloqueado'
    default:
      return null
  }
}
