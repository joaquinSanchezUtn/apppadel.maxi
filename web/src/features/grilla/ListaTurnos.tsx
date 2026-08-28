import { estadoVisualDeTurno, type GrillaTurno } from '@apppadel/core'
import { TurnoFila } from './TurnoFila'

type ListaTurnosProps = {
  turnos: GrillaTurno[]
  turnoSeleccionadoId: number | null
  onTocarTurno: (turnoId: number) => void
}

/** Lista de turnos de la cancha activa, una fila por turno. */
export function ListaTurnos({ turnos, turnoSeleccionadoId, onTocarTurno }: ListaTurnosProps) {
  return (
    <div className="lista-turnos">
      {turnos.map((turno) => (
        <TurnoFila
          key={turno.turnoId}
          turno={turno}
          estadoVisual={estadoVisualDeTurno(turno, turnoSeleccionadoId)}
          onTocar={onTocarTurno}
        />
      ))}
    </div>
  )
}
