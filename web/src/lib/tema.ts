const CLAVE = 'apppadel-tema'

export type Tema = 'dark' | 'light'

/** Lee el tema guardado o devuelve oscuro por defecto. */
export function leerTema(): Tema {
  const guardado = localStorage.getItem(CLAVE)
  return guardado === 'light' ? 'light' : 'dark'
}

/** Aplica el tema al documento y lo persiste. */
export function aplicarTema(tema: Tema): void {
  document.documentElement.setAttribute('data-theme', tema)
  localStorage.setItem(CLAVE, tema)
}

/** Alterna entre oscuro y claro. */
export function alternarTema(): Tema {
  const siguiente = leerTema() === 'dark' ? 'light' : 'dark'
  aplicarTema(siguiente)
  return siguiente
}

/** Inicializa el tema al cargar la app. */
export function initTema(): void {
  aplicarTema(leerTema())
}
