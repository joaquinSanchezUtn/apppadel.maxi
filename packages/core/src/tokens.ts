/** Generado por packages/design-tokens — no editar a mano */

export const tokens = {
  "color": {
    "dark": {
      "fondo": "#0A0E14",
      "superficie": "#131A24",
      "borde": "#1F2A38",
      "texto": "#F2F5F9",
      "textoSecundario": "#8B97A8",
      "acento": "#2D6BE0",
      "acentoTexto": "#6EA3FF",
      "rival": "#FF7A1F",
      "positivo": "#B8F534"
    },
    "light": {
      "fondo": "#F2F5F9",
      "superficie": "#FFFFFF",
      "borde": "#D8DEE6",
      "texto": "#0A0E14",
      "textoSecundario": "#5A6577",
      "acento": "#2D6BE0",
      "acentoTexto": "#1E4FA8",
      "rival": "#E56A10",
      "positivo": "#6BA812"
    }
  },
  "font": {
    "cifras": "Barlow Condensed",
    "texto": "Inter"
  },
  "radius": {
    "sm": "12px",
    "md": "16px"
  },
  "spacing": {
    "xs": "4px",
    "sm": "8px",
    "md": "16px",
    "lg": "24px",
    "xl": "32px"
  }
} as const

export type Tema = 'dark' | 'light'

export const colores = {
  dark: tokens.color.dark,
  light: tokens.color.light,
} as const

export function cssVar(nombre: keyof typeof tokens.color.dark, tema: Tema = 'dark'): string {
  const clave = nombre.replace(/([A-Z])/g, '-$1').toLowerCase()
  return colores[tema][nombre]
}
