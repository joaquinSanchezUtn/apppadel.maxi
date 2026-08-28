import { contarTurnosLibres, type GrillaCancha } from '@apppadel/core'
import { Home } from 'lucide-react'

type ChipsCanchasProps = {
  canchas: GrillaCancha[]
  canchaActivaId: number | null
  onSeleccionar: (canchaId: number) => void
}

/** Scroll horizontal de canchas del complejo, con la cantidad de turnos libres de cada una. */
export function ChipsCanchas({ canchas, canchaActivaId, onSeleccionar }: ChipsCanchasProps) {
  if (canchas.length === 0) {
    return null
  }

  return (
    <div className="chips-canchas" role="tablist" aria-label="Elegir cancha">
      {canchas.map((cancha) => {
        const libres = contarTurnosLibres(cancha)
        const activa = cancha.canchaId === canchaActivaId
        return (
          <button
            key={cancha.canchaId}
            type="button"
            role="tab"
            aria-selected={activa}
            className={`chips-canchas__chip${activa ? ' chips-canchas__chip--activo' : ''}`}
            onClick={() => onSeleccionar(cancha.canchaId)}
          >
            {cancha.techada && <Home size={16} />}
            <span className={libres === 0 ? 'chips-canchas__sin-libres' : undefined}>
              {cancha.nombre} · {libres} libres
            </span>
          </button>
        )
      })}
    </div>
  )
}
