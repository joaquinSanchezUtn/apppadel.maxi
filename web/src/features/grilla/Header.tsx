import { ChevronLeft } from 'lucide-react'
import { Link } from 'react-router-dom'

type HeaderProps = {
  nombre: string
  subtitulo: string
}

/** Encabezado de la pantalla 2: flecha atrás, nombre del complejo y un subtítulo chico. */
export function Header({ nombre, subtitulo }: HeaderProps) {
  return (
    <header className="grilla-header">
      <Link to="/" className="grilla-header__volver" aria-label="Volver">
        <ChevronLeft size={16} />
      </Link>
      <div className="grilla-header__texto">
        <h1 className="grilla-header__nombre">{nombre}</h1>
        <p className="grilla-header__subtitulo">{subtitulo}</p>
      </div>
    </header>
  )
}
