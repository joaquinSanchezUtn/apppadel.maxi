import {
  etiquetaEstado,
  formatearHora,
  formatearPrecio,
  puedeSeleccionarseTurno,
  type EstadoVisualTurno,
  type GrillaTurno,
} from '@apppadel/core'
import { Lock } from 'lucide-react'

type TurnoFilaProps = {
  turno: GrillaTurno
  estadoVisual: EstadoVisualTurno
  onTocar: (turnoId: number) => void
}

/** Una fila de la grilla: hora a la izquierda, precio o estado a la derecha (DISENO.md sección 6). */
export function TurnoFila({ turno, estadoVisual, onTocar }: TurnoFilaProps) {
  const accionable = puedeSeleccionarseTurno(turno)
  const etiqueta = etiquetaEstado(estadoVisual)
  const clase = `turno-fila turno-fila--${estadoVisual}`

  const contenido = (
    <>
      <div className="turno-fila__izquierda">
        <span className="turno-fila__hora">{formatearHora(turno.inicio)}</span>
        <span className="turno-fila__rango">a {formatearHora(turno.fin)}</span>
      </div>
      <div className="turno-fila__derecha">
        {estadoVisual === 'bloqueado' && <Lock size={12} />}
        {etiqueta ? (
          <span className="turno-fila__etiqueta">{etiqueta}</span>
        ) : (
          <span className="turno-fila__precio">{formatearPrecio(turno.precio)}</span>
        )}
      </div>
    </>
  )

  if (!accionable) {
    return <div className={clase}>{contenido}</div>
  }

  return (
    <button type="button" className={clase} onClick={() => onTocar(turno.turnoId)}>
      {contenido}
    </button>
  )
}
