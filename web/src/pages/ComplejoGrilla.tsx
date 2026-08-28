import { formatearHora, useGrilla, type GrillaCancha } from '@apppadel/core'
import { RefreshCw } from 'lucide-react'
import { useEffect } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { BotonReservar } from '../features/grilla/BotonReservar'
import { ChipsCanchas } from '../features/grilla/ChipsCanchas'
import '../features/grilla/grilla.css'
import { EstadoVacio } from '../features/grilla/EstadoVacio'
import { Header } from '../features/grilla/Header'
import { ListaTurnos } from '../features/grilla/ListaTurnos'
import { TiraDias } from '../features/grilla/TiraDias'
import { hoyISO, sumarDias } from '../lib/fecha'

/**
 * Cuenta canchas y calcula el horario del día (min inicio a max fin de todos los turnos), que
 * es lo único derivable de GrillaResponse: el endpoint no manda zona ni horario general del
 * complejo (esos campos no existen en el contrato de la pantalla 2).
 */
function construirSubtitulo(canchas: GrillaCancha[]): string {
  const cantidad = canchas.length
  const etiquetaCanchas = `${cantidad} cancha${cantidad === 1 ? '' : 's'}`
  const turnos = canchas.flatMap((cancha) => cancha.turnos)
  if (turnos.length === 0) {
    return etiquetaCanchas
  }
  const inicios = turnos.map((turno) => turno.inicio).sort()
  const fines = turnos.map((turno) => turno.fin).sort()
  const desde = formatearHora(inicios[0])
  const hasta = formatearHora(fines[fines.length - 1])
  return `${etiquetaCanchas} · ${desde} a ${hasta}`
}

/** Pantalla 2: grilla del complejo (canchas x horarios), ruta /c/:slug. */
export function ComplejoGrilla() {
  const { slug = '' } = useParams()
  const [searchParams, setSearchParams] = useSearchParams()
  const navigate = useNavigate()

  const fecha = searchParams.get('fecha') || hoyISO()
  const canchaParam = searchParams.get('cancha')
  const canchaId = canchaParam ? Number(canchaParam) : null

  const { estado, derivados, acciones } = useGrilla({ slug, fecha, canchaId })

  // La cancha por defecto la elige la regla `elegirCanchaActiva` en core; acá solo la reflejamos
  // en la URL para que se pueda compartir el link con la cancha ya elegida.
  useEffect(() => {
    if (derivados.canchaActivaId != null && derivados.canchaActivaId !== canchaId) {
      const siguientes = new URLSearchParams(searchParams)
      siguientes.set('cancha', String(derivados.canchaActivaId))
      setSearchParams(siguientes, { replace: true })
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [derivados.canchaActivaId])

  function cambiarFecha(nuevaFecha: string) {
    const siguientes = new URLSearchParams(searchParams)
    siguientes.set('fecha', nuevaFecha)
    siguientes.delete('cancha')
    setSearchParams(siguientes)
  }

  function cambiarCancha(nuevaCanchaId: number) {
    const siguientes = new URLSearchParams(searchParams)
    siguientes.set('cancha', String(nuevaCanchaId))
    setSearchParams(siguientes)
  }

  function reservar() {
    const resumen = derivados.resumenSeleccion
    if (!resumen || !estado.grilla) {
      return
    }
    navigate('/proximamente', {
      state: {
        complejoNombre: estado.grilla.complejoNombre,
        canchaNombre: resumen.canchaNombre,
        fecha,
        inicio: resumen.inicio,
        fin: resumen.fin,
        precio: resumen.precio,
      },
    })
  }

  if (estado.estado === 'error' && estado.error?.tipo === 'complejoNoEncontrado') {
    return (
      <main className="grilla-pantalla-centrada">
        <p>No encontramos ese complejo</p>
        <Link to="/">Volver al inicio</Link>
      </main>
    )
  }

  if (estado.estado === 'error' && estado.error?.tipo === 'fechaFueraDeRango') {
    return (
      <main className="grilla-pantalla-centrada">
        <p>Esa fecha no está disponible para este complejo</p>
        <button type="button" onClick={() => cambiarFecha(hoyISO())}>
          Ver hoy
        </button>
      </main>
    )
  }

  if (estado.estado === 'error') {
    return (
      <main className="grilla-pantalla-centrada">
        <p className="grilla-error">No pudimos cargar la grilla</p>
        <button type="button" onClick={acciones.reintentar}>
          <RefreshCw size={16} />
          Reintentar
        </button>
      </main>
    )
  }

  if (estado.estado === 'cargando') {
    return (
      <main className="grilla">
        <div className="grilla-esqueleto">
          <div className="grilla-esqueleto__tira" />
          <div className="grilla-esqueleto__chips" />
          <div className="grilla-esqueleto__fila" />
          <div className="grilla-esqueleto__fila" />
          <div className="grilla-esqueleto__fila" />
          <div className="grilla-esqueleto__fila" />
          <div className="grilla-esqueleto__fila" />
        </div>
      </main>
    )
  }

  const grilla = estado.grilla
  if (!grilla) {
    return null
  }

  return (
    <main className="grilla">
      <Header nombre={grilla.complejoNombre} subtitulo={construirSubtitulo(grilla.canchas)} />
      <TiraDias fechaSeleccionada={fecha} onSeleccionar={cambiarFecha} />
      <ChipsCanchas
        canchas={grilla.canchas}
        canchaActivaId={derivados.canchaActivaId}
        onSeleccionar={cambiarCancha}
      />
      {derivados.hayTurnosLibres ? (
        <ListaTurnos
          turnos={derivados.turnosVisibles}
          turnoSeleccionadoId={estado.turnoSeleccionadoId}
          onTocarTurno={acciones.seleccionarTurno}
        />
      ) : (
        <EstadoVacio onVerManana={() => cambiarFecha(sumarDias(fecha, 1))} />
      )}
      {derivados.resumenSeleccion && (
        <BotonReservar resumen={derivados.resumenSeleccion} onReservar={reservar} />
      )}
    </main>
  )
}
