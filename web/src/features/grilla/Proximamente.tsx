import { formatearPrecio, formatearRangoHorario } from '@apppadel/core'
import { formatearFechaLarga } from '../../lib/fecha'

export type ResumenProximamente = {
  complejoNombre: string
  canchaNombre: string
  /** Fecha "YYYY-MM-DD" del turno elegido. */
  fecha: string
  inicio: string
  fin: string
  precio: number
}

type ProximamenteProps = {
  resumen: ResumenProximamente
  onVolver: () => void
}

/** Pantalla placeholder que muestra el resumen del turno elegido (la reserva llega en el paso 3). */
export function Proximamente({ resumen, onVolver }: ProximamenteProps) {
  return (
    <main className="proximamente">
      <h1 className="proximamente__titulo">Reservar · Próximamente</h1>
      <div className="proximamente__card">
        <p className="proximamente__complejo">{resumen.complejoNombre}</p>
        <p className="proximamente__cancha">{resumen.canchaNombre}</p>
        <p className="proximamente__horario">
          {formatearFechaLarga(resumen.fecha)} · {formatearRangoHorario(resumen.inicio, resumen.fin)}
        </p>
        <p className="proximamente__precio">{formatearPrecio(resumen.precio)}</p>
      </div>
      <button type="button" className="proximamente__volver" onClick={onVolver}>
        Volver a la grilla
      </button>
    </main>
  )
}
