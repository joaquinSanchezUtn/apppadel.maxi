import { describe, expect, it } from 'vitest'
import { etiquetaEstado, formatearHora, formatearPrecio, formatearRangoHorario } from './formato'

describe('formatearPrecio', () => {
  it('agrupa de miles con punto, sin decimales', () => {
    expect(formatearPrecio(15000)).toBe('$ 15.000')
  })

  it('redondea centavos', () => {
    expect(formatearPrecio(1500.5)).toBe('$ 1.501')
  })

  it('números chicos sin separador', () => {
    expect(formatearPrecio(900)).toBe('$ 900')
  })

  it('millones con dos separadores', () => {
    expect(formatearPrecio(1234567)).toBe('$ 1.234.567')
  })

  it('cero', () => {
    expect(formatearPrecio(0)).toBe('$ 0')
  })

  it('negativos (por si acaso, aunque no debería pasar en la grilla)', () => {
    expect(formatearPrecio(-500)).toBe('-$ 500')
  })
})

describe('formatearHora', () => {
  it('extrae HH:mm de un ISO sin zona', () => {
    expect(formatearHora('2026-03-10T08:00:00')).toBe('08:00')
  })

  it('funciona con horas de dos dígitos altas', () => {
    expect(formatearHora('2026-03-10T23:30:00')).toBe('23:30')
  })

  it('tira error con una fecha inválida', () => {
    expect(() => formatearHora('2026-03-10')).toThrow()
  })
})

describe('formatearRangoHorario', () => {
  it('combina inicio y fin con "a"', () => {
    expect(formatearRangoHorario('2026-03-10T08:00:00', '2026-03-10T09:30:00')).toBe('08:00 a 09:30')
  })
})

describe('etiquetaEstado', () => {
  it('"Tu reserva" para tuReserva', () => {
    expect(etiquetaEstado('tuReserva')).toBe('Tu reserva')
  })

  it('"Ocupado" para ocupado', () => {
    expect(etiquetaEstado('ocupado')).toBe('Ocupado')
  })

  it('"Bloqueado" para bloqueado', () => {
    expect(etiquetaEstado('bloqueado')).toBe('Bloqueado')
  })

  it('null para libre, seleccionado y pasado (se muestra el precio, no una etiqueta)', () => {
    expect(etiquetaEstado('libre')).toBeNull()
    expect(etiquetaEstado('seleccionado')).toBeNull()
    expect(etiquetaEstado('pasado')).toBeNull()
  })
})
