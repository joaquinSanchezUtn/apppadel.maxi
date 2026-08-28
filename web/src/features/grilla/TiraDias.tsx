import { DIAS_VENTANA_TIRA, diaDelMes, etiquetaDiaSemana, generarDiasTira, hoyISO } from '../../lib/fecha'

type TiraDiasProps = {
  fechaSeleccionada: string
  onSeleccionar: (fecha: string) => void
  cantidadDias?: number
}

/** Scroll horizontal de chips, uno por día desde hoy hasta hoy + anticipación (DISENO.md sección 6). */
export function TiraDias({ fechaSeleccionada, onSeleccionar, cantidadDias = DIAS_VENTANA_TIRA }: TiraDiasProps) {
  const hoy = hoyISO()
  const dias = generarDiasTira(hoy, cantidadDias)

  return (
    <div className="tira-dias" role="tablist" aria-label="Elegir día">
      {dias.map((dia) => {
        const activo = dia === fechaSeleccionada
        return (
          <button
            key={dia}
            type="button"
            role="tab"
            aria-selected={activo}
            className={`tira-dias__chip${activo ? ' tira-dias__chip--activo' : ''}`}
            onClick={() => onSeleccionar(dia)}
          >
            <span className="tira-dias__etiqueta">{dia === hoy ? 'Hoy' : etiquetaDiaSemana(dia)}</span>
            <span className="tira-dias__numero">{diaDelMes(dia)}</span>
          </button>
        )
      })}
    </div>
  )
}
