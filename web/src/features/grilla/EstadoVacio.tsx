type EstadoVacioProps = {
  onVerManana: () => void
}

/** Estado de la lista cuando no quedan turnos libres en el día elegido. */
export function EstadoVacio({ onVerManana }: EstadoVacioProps) {
  return (
    <div className="estado-vacio">
      <p className="estado-vacio__texto">No quedan turnos hoy</p>
      <button type="button" className="estado-vacio__boton" onClick={onVerManana}>
        Ver mañana
      </button>
    </div>
  )
}
