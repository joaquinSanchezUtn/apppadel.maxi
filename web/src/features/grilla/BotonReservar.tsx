import { formatearHora, formatearPrecio, type ResumenSeleccion } from '@apppadel/core'

type BotonReservarProps = {
  resumen: ResumenSeleccion
  onReservar: () => void
}

/** Botón fijo abajo que aparece solo cuando hay un turno seleccionado. */
export function BotonReservar({ resumen, onReservar }: BotonReservarProps) {
  return (
    <div className="boton-reservar-contenedor">
      <button type="button" className="boton-reservar" onClick={onReservar}>
        Reservar {formatearHora(resumen.inicio)} · {formatearPrecio(resumen.precio)}
      </button>
    </div>
  )
}
