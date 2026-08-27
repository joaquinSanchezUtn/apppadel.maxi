import type { paths } from './api';

/** Respuesta tipada de GET /health. */
export type HealthResponse =
  paths['/health']['get']['responses']['200']['content']['application/json'];

export type ApiClientOptions = {
  /** URL base del backend (vacío = mismo origen, p. ej. proxy de Vite). */
  baseUrl?: string;
};

/**
 * Cliente HTTP mínimo tipado desde el OpenAPI generado.
 */
export function createApiClient(options: ApiClientOptions = {}) {
  const baseUrl = options.baseUrl ?? '';

  async function get<T>(path: string): Promise<T> {
    const response = await fetch(`${baseUrl}${path}`);
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    }
    return response.json() as Promise<T>;
  }

  return {
    health: () => get<HealthResponse>('/health'),
  };
}

export type ApiClient = ReturnType<typeof createApiClient>;
