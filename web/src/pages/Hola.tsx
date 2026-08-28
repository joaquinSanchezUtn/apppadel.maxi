import { createApiClient } from '@apppadel/core'
import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { alternarTema, leerTema, type Tema } from '../lib/tema'

const api = createApiClient()

/** Pantalla "hola": prueba de punta a punta contra GET /health. */
export function Hola() {
  const [tema, setTema] = useState<Tema>(leerTema())
  const { data, isLoading, error } = useQuery({
    queryKey: ['health'],
    queryFn: () => api.health(),
  })

  return (
    <main className="hola">
      <div className="hola__header">
        <h1>Hola</h1>
        <button
          type="button"
          className="hola__tema"
          onClick={() => setTema(alternarTema())}
        >
          Tema: {tema === 'dark' ? 'oscuro' : 'claro'}
        </button>
      </div>
      {isLoading && <p>Cargando…</p>}
      {error && <p role="alert">Error: {String(error)}</p>}
      {data && <pre>{JSON.stringify(data, null, 2)}</pre>}
    </main>
  )
}
