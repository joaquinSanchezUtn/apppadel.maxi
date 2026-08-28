/**
 * Hook de la pantalla 2 (grilla). Junta la consulta a la API (TanStack Query) con las reglas de
 * comportamiento puras del módulo y expone EstadoGrilla/DerivadosGrilla/AccionesGrilla, sin nada
 * de DOM ni de React Router: la fecha y la cancha las decide quien llama (en web, la URL).
 */
import { useQuery } from '@tanstack/react-query'
import { useEffect, useMemo, useState } from 'react'
import { fetchGrilla, mapearErrorGrilla } from './api'
import {
  alternarSeleccionDeTurno,
  elegirCanchaActiva,
  hayTurnosLibres,
  resumenDeSeleccion,
  turnosVisiblesDeCancha,
} from './reglas'
import type { AccionesGrilla, DerivadosGrilla, EstadoGrilla, GrillaCancha } from './tipos'

export type ParametrosUseGrilla = {
  slug: string
  /** Fecha "YYYY-MM-DD". */
  fecha: string
  /** Cancha pedida (por ejemplo, desde la URL). Sin pedido, se usa la regla por defecto. */
  canchaId?: number | null
  baseUrl?: string
}

export type ResultadoUseGrilla = {
  estado: EstadoGrilla
  derivados: DerivadosGrilla
  acciones: AccionesGrilla
}

function buscarTurno(canchas: GrillaCancha[], turnoId: number) {
  for (const cancha of canchas) {
    const turno = cancha.turnos.find((t) => t.turnoId === turnoId)
    if (turno) {
      return turno
    }
  }
  return null
}

export function useGrilla(parametros: ParametrosUseGrilla): ResultadoUseGrilla {
  const { slug, fecha, canchaId = null, baseUrl } = parametros
  const [turnoSeleccionadoId, setTurnoSeleccionadoId] = useState<number | null>(null)

  const consulta = useQuery({
    queryKey: ['grilla', slug, fecha],
    queryFn: () => fetchGrilla({ slug, fecha, baseUrl }),
    retry: false,
  })

  // Cambiar de día (o de complejo) invalida cualquier selección anterior.
  useEffect(() => {
    setTurnoSeleccionadoId(null)
  }, [slug, fecha])

  const canchas = consulta.data?.canchas ?? []

  const canchaActivaId = useMemo(
    () => elegirCanchaActiva(canchas, canchaId),
    [canchas, canchaId],
  )

  const turnosVisibles = useMemo(
    () => turnosVisiblesDeCancha(canchas, canchaActivaId),
    [canchas, canchaActivaId],
  )

  const resumenSeleccion = useMemo(
    () => resumenDeSeleccion(canchas, canchaActivaId, turnoSeleccionadoId),
    [canchas, canchaActivaId, turnoSeleccionadoId],
  )

  const estado: EstadoGrilla = {
    estado: consulta.isError ? 'error' : consulta.isPending ? 'cargando' : 'listo',
    grilla: consulta.data ?? null,
    error: consulta.isError ? mapearErrorGrilla(consulta.error) : null,
    turnoSeleccionadoId,
  }

  const derivados: DerivadosGrilla = {
    canchaActivaId,
    canchas,
    turnosVisibles,
    hayTurnosLibres: hayTurnosLibres(turnosVisibles),
    resumenSeleccion,
  }

  const acciones: AccionesGrilla = {
    seleccionarTurno: (turnoId) => {
      const turno = buscarTurno(canchas, turnoId)
      if (!turno) {
        return
      }
      setTurnoSeleccionadoId((actual) => alternarSeleccionDeTurno(actual, turno))
    },
    limpiarSeleccion: () => setTurnoSeleccionadoId(null),
    reintentar: () => {
      void consulta.refetch()
    },
  }

  return { estado, derivados, acciones }
}
