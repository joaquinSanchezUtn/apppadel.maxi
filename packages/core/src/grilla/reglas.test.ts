import { describe, expect, it } from 'vitest'
import {
  alternarSeleccionDeTurno,
  contarTurnosLibres,
  elegirCanchaActiva,
  estadoVisualDeTurno,
  hayTurnosLibres,
  puedeSeleccionarseTurno,
  resumenDeSeleccion,
  turnosVisiblesDeCancha,
} from './reglas'
import type { GrillaCancha, GrillaTurno } from './tipos'

function turno(parcial: Partial<GrillaTurno> & { turnoId: number }): GrillaTurno {
  return {
    inicio: '2026-03-10T08:00:00',
    fin: '2026-03-10T09:30:00',
    estado: 'LIBRE',
    precio: 1000,
    esDeLaSesionActual: false,
    ...parcial,
  }
}

function cancha(parcial: Partial<GrillaCancha> & { canchaId: number }): GrillaCancha {
  return {
    nombre: `Cancha ${parcial.canchaId}`,
    techada: false,
    turnos: [],
    ...parcial,
  }
}

describe('elegirCanchaActiva', () => {
  it('respeta la cancha pedida si existe entre las canchas', () => {
    const canchas = [cancha({ canchaId: 1 }), cancha({ canchaId: 2 })]
    expect(elegirCanchaActiva(canchas, 2)).toBe(2)
  })

  it('sin pedido, elige la primera cancha con turnos libres', () => {
    const canchas = [
      cancha({ canchaId: 1, turnos: [turno({ turnoId: 1, estado: 'OCUPADO' })] }),
      cancha({ canchaId: 2, turnos: [turno({ turnoId: 2, estado: 'LIBRE' })] }),
    ]
    expect(elegirCanchaActiva(canchas, null)).toBe(2)
  })

  it('si ninguna cancha tiene libres, elige la primera', () => {
    const canchas = [
      cancha({ canchaId: 1, turnos: [turno({ turnoId: 1, estado: 'OCUPADO' })] }),
      cancha({ canchaId: 2, turnos: [turno({ turnoId: 2, estado: 'BLOQUEADO' })] }),
    ]
    expect(elegirCanchaActiva(canchas, null)).toBe(1)
  })

  it('si se pide una cancha inexistente, cae al criterio por defecto', () => {
    const canchas = [cancha({ canchaId: 1, turnos: [turno({ turnoId: 1, estado: 'LIBRE' })] })]
    expect(elegirCanchaActiva(canchas, 999)).toBe(1)
  })

  it('sin canchas, devuelve null', () => {
    expect(elegirCanchaActiva([], null)).toBeNull()
  })
})

describe('contarTurnosLibres', () => {
  it('cuenta solo los turnos LIBRE', () => {
    const c = cancha({
      canchaId: 1,
      turnos: [
        turno({ turnoId: 1, estado: 'LIBRE' }),
        turno({ turnoId: 2, estado: 'OCUPADO' }),
        turno({ turnoId: 3, estado: 'LIBRE' }),
        turno({ turnoId: 4, estado: 'BLOQUEADO' }),
      ],
    })
    expect(contarTurnosLibres(c)).toBe(2)
  })

  it('cero si no hay turnos', () => {
    expect(contarTurnosLibres(cancha({ canchaId: 1 }))).toBe(0)
  })
})

describe('turnosVisiblesDeCancha', () => {
  const canchas = [
    cancha({ canchaId: 1, turnos: [turno({ turnoId: 1 })] }),
    cancha({ canchaId: 2, turnos: [turno({ turnoId: 2 }), turno({ turnoId: 3 })] }),
  ]

  it('devuelve los turnos de la cancha activa', () => {
    expect(turnosVisiblesDeCancha(canchas, 2)).toHaveLength(2)
  })

  it('lista vacía si la cancha activa es null', () => {
    expect(turnosVisiblesDeCancha(canchas, null)).toEqual([])
  })

  it('lista vacía si la cancha activa no existe', () => {
    expect(turnosVisiblesDeCancha(canchas, 999)).toEqual([])
  })
})

describe('estadoVisualDeTurno', () => {
  it('PASADO pisa cualquier otro estado', () => {
    expect(estadoVisualDeTurno(turno({ turnoId: 1, estado: 'PASADO' }), 1)).toBe('pasado')
  })

  it('BLOQUEADO', () => {
    expect(estadoVisualDeTurno(turno({ turnoId: 1, estado: 'BLOQUEADO' }), null)).toBe('bloqueado')
  })

  it('OCUPADO de la sesión actual es "tuReserva"', () => {
    const t = turno({ turnoId: 1, estado: 'OCUPADO', esDeLaSesionActual: true })
    expect(estadoVisualDeTurno(t, null)).toBe('tuReserva')
  })

  it('OCUPADO de otra sesión es "ocupado"', () => {
    const t = turno({ turnoId: 1, estado: 'OCUPADO', esDeLaSesionActual: false })
    expect(estadoVisualDeTurno(t, null)).toBe('ocupado')
  })

  it('LIBRE y seleccionado es "seleccionado"', () => {
    const t = turno({ turnoId: 1, estado: 'LIBRE' })
    expect(estadoVisualDeTurno(t, 1)).toBe('seleccionado')
  })

  it('LIBRE sin seleccionar es "libre"', () => {
    const t = turno({ turnoId: 1, estado: 'LIBRE' })
    expect(estadoVisualDeTurno(t, 2)).toBe('libre')
  })
})

describe('puedeSeleccionarseTurno', () => {
  it('solo LIBRE es seleccionable', () => {
    expect(puedeSeleccionarseTurno(turno({ turnoId: 1, estado: 'LIBRE' }))).toBe(true)
    expect(puedeSeleccionarseTurno(turno({ turnoId: 1, estado: 'OCUPADO' }))).toBe(false)
    expect(puedeSeleccionarseTurno(turno({ turnoId: 1, estado: 'BLOQUEADO' }))).toBe(false)
    expect(puedeSeleccionarseTurno(turno({ turnoId: 1, estado: 'PASADO' }))).toBe(false)
  })
})

describe('alternarSeleccionDeTurno', () => {
  it('selecciona un turno libre sin selección previa', () => {
    const t = turno({ turnoId: 5, estado: 'LIBRE' })
    expect(alternarSeleccionDeTurno(null, t)).toBe(5)
  })

  it('deselecciona si se toca el turno ya seleccionado', () => {
    const t = turno({ turnoId: 5, estado: 'LIBRE' })
    expect(alternarSeleccionDeTurno(5, t)).toBeNull()
  })

  it('reemplaza la selección al tocar otro turno libre', () => {
    const t = turno({ turnoId: 7, estado: 'LIBRE' })
    expect(alternarSeleccionDeTurno(5, t)).toBe(7)
  })

  it('no cambia nada si el turno tocado no es seleccionable', () => {
    const t = turno({ turnoId: 7, estado: 'OCUPADO' })
    expect(alternarSeleccionDeTurno(5, t)).toBe(5)
  })
})

describe('hayTurnosLibres', () => {
  it('true si algún turno está LIBRE', () => {
    expect(
      hayTurnosLibres([turno({ turnoId: 1, estado: 'OCUPADO' }), turno({ turnoId: 2, estado: 'LIBRE' })]),
    ).toBe(true)
  })

  it('false sin turnos libres', () => {
    expect(hayTurnosLibres([turno({ turnoId: 1, estado: 'OCUPADO' })])).toBe(false)
  })

  it('false con lista vacía', () => {
    expect(hayTurnosLibres([])).toBe(false)
  })
})

describe('resumenDeSeleccion', () => {
  const canchas = [
    cancha({
      canchaId: 1,
      nombre: 'Cancha 1',
      turnos: [turno({ turnoId: 10, estado: 'LIBRE', precio: 5000 })],
    }),
  ]

  it('arma el resumen con cancha y turno activos', () => {
    expect(resumenDeSeleccion(canchas, 1, 10)).toEqual({
      canchaId: 1,
      canchaNombre: 'Cancha 1',
      turnoId: 10,
      inicio: '2026-03-10T08:00:00',
      fin: '2026-03-10T09:30:00',
      precio: 5000,
    })
  })

  it('null sin cancha activa', () => {
    expect(resumenDeSeleccion(canchas, null, 10)).toBeNull()
  })

  it('null sin turno seleccionado', () => {
    expect(resumenDeSeleccion(canchas, 1, null)).toBeNull()
  })

  it('null si el turno seleccionado ya no es libre', () => {
    const canchasConReserva = [
      cancha({
        canchaId: 1,
        turnos: [turno({ turnoId: 10, estado: 'OCUPADO' })],
      }),
    ]
    expect(resumenDeSeleccion(canchasConReserva, 1, 10)).toBeNull()
  })
})
