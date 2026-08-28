import { useLocation, useNavigate } from 'react-router-dom'
import '../features/grilla/grilla.css'
import { Proximamente as ProximamenteVista, type ResumenProximamente } from '../features/grilla/Proximamente'

/** Ruta /proximamente: placeholder de la reserva (paso 3), muestra el resumen del turno elegido. */
export function Proximamente() {
  const location = useLocation()
  const navigate = useNavigate()
  const resumen = location.state as ResumenProximamente | null

  if (!resumen) {
    return (
      <main className="grilla-pantalla-centrada">
        <p>Todavía no elegiste ningún turno</p>
        <button type="button" onClick={() => navigate('/')}>
          Volver al inicio
        </button>
      </main>
    )
  }

  return <ProximamenteVista resumen={resumen} onVolver={() => navigate(-1)} />
}
