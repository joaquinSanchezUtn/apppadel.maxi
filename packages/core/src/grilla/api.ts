/**
 * Acceso HTTP a `GET /complejos/{slug}/grilla?fecha=`. Separado de `client.ts` porque necesita
 * leer el cuerpo `ProblemDetail` de los errores (404/400) para distinguir "complejo no
 * encontrado" de "fecha fuera de rango" (ver `ManejadorErroresGlobal` en el backend).
 */
import type { ErrorGrilla, GrillaResponse } from './tipos'

/** Error HTTP de la grilla, con el `type` de RFC 7807 cuando el backend lo manda. */
export class ErrorApiGrilla extends Error {
  readonly status: number
  readonly tipoProblema: string | null
  readonly detalle: Record<string, unknown>

  constructor(
    status: number,
    tipoProblema: string | null,
    mensaje: string,
    detalle: Record<string, unknown> = {},
  ) {
    super(mensaje)
    this.name = 'ErrorApiGrilla'
    this.status = status
    this.tipoProblema = tipoProblema
    this.detalle = detalle
  }
}

export type ParametrosFetchGrilla = {
  slug: string
  /** Fecha "YYYY-MM-DD". */
  fecha: string
  /** URL base del backend (vacío = mismo origen, p. ej. proxy de Vite). */
  baseUrl?: string
}

export async function fetchGrilla({
  slug,
  fecha,
  baseUrl = '',
}: ParametrosFetchGrilla): Promise<GrillaResponse> {
  const url = `${baseUrl}/complejos/${encodeURIComponent(slug)}/grilla?fecha=${encodeURIComponent(fecha)}`
  const respuesta = await fetch(url)
  if (!respuesta.ok) {
    const cuerpo = await respuesta.json().catch(() => null)
    throw new ErrorApiGrilla(
      respuesta.status,
      typeof cuerpo?.type === 'string' ? cuerpo.type : null,
      typeof cuerpo?.detail === 'string' ? cuerpo.detail : `HTTP ${respuesta.status}`,
      cuerpo ?? {},
    )
  }
  return (await respuesta.json()) as GrillaResponse
}

/** Traduce el error de red/HTTP a un `ErrorGrilla` que la vista puede mostrar sin conocer HTTP. */
export function mapearErrorGrilla(error: unknown): ErrorGrilla {
  if (error instanceof ErrorApiGrilla) {
    if (error.tipoProblema === '/errores/complejo-no-encontrado') {
      return { tipo: 'complejoNoEncontrado' }
    }
    if (error.tipoProblema === '/errores/fecha-fuera-de-rango') {
      return {
        tipo: 'fechaFueraDeRango',
        minima: typeof error.detalle.minima === 'string' ? error.detalle.minima : null,
        maxima: typeof error.detalle.maxima === 'string' ? error.detalle.maxima : null,
      }
    }
  }
  return { tipo: 'desconocido' }
}
