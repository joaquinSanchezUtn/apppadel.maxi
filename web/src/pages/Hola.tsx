import { createApiClient } from '@apppadel/core'
import { useQuery } from '@tanstack/react-query'

const api = createApiClient()

/** Pantalla "hola": prueba de punta a punta contra GET /health. */
export function Hola() {
  const { data, isLoading, error } = useQuery({
    queryKey: ['health'],
    queryFn: () => api.health(),
  })

  return (
    <main className="hola">
      <h1>Hola</h1>
      {isLoading && <p>Cargando…</p>}
      {error && <p role="alert">Error: {String(error)}</p>}
      {data && <pre>{JSON.stringify(data, null, 2)}</pre>}
    </main>
  )
}
