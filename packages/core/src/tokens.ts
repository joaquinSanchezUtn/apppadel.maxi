/** Generado por packages/design-tokens — no editar a mano */

export const tokens = {
  "color": {
    "dark": {
      "fondo": "#0A0E14",
      "superficie": "#131A24",
      "superficieSeleccion": "#1A2740",
      "borde": "#1F2A38",
      "texto": "#F2F5F9",
      "textoSecundario": "#8B97A8",
      "acento": "#2D6BE0",
      "acentoTexto": "#6EA3FF",
      "sobreAcento": "#FFFFFF",
      "sobreAcentoSuave": "#DCE8FF",
      "positivo": "#B8F534",
      "rival": "#FF7A1F",
      "sobreRival": "#0A0E14",
      "error": "#FF5C5C"
    },
    "light": {
      "fondo": "#F4F6F9",
      "superficie": "#FFFFFF",
      "superficieSeleccion": "#EAF1FF",
      "borde": "#E1E6EE",
      "texto": "#0A0E14",
      "textoSecundario": "#5B6778",
      "acento": "#2D6BE0",
      "acentoTexto": "#1F55C2",
      "sobreAcento": "#FFFFFF",
      "sobreAcentoSuave": "#DCE8FF",
      "positivo": "#5E9A00",
      "rival": "#E8650F",
      "sobreRival": "#FFFFFF",
      "error": "#D42F2F"
    }
  },
  "opacidad": {
    "atenuado": 0.5,
    "pasado": 0.35
  },
  "tipografia": {
    "familia": {
      "inter": "Inter",
      "barlow": "Barlow Condensed"
    },
    "tamano": {
      "display": 64,
      "cifraGrande": 44,
      "hora": 22,
      "numeroDia": 20,
      "precio": 18,
      "horaMatriz": 18,
      "titulo": 15,
      "cuerpo": 13,
      "etiqueta": 12,
      "micro": 11
    },
    "lineHeight": {
      "barlow": 1,
      "inter": 1.4
    }
  },
  "espaciado": {
    "4": 4,
    "6": 6,
    "8": 8,
    "12": 12,
    "16": 16,
    "24": 24,
    "32": 32,
    "pantallaWeb": 14,
    "pantallaDesktop": 16,
    "separacionFilas": 6,
    "separacionBloques": 12
  },
  "radio": {
    "chip": 10,
    "control": 12,
    "card": 16,
    "pill": 999
  },
  "borde": {
    "ancho": 1
  },
  "transicion": {
    "rapida": "150ms"
  },
  "toque": {
    "minimo": 44,
    "filaDesktop": 40
  }
} as const

export type Tema = 'dark' | 'light'

export const colores = {
  dark: tokens.color.dark,
  light: tokens.color.light,
} as const

export function colorToken(nombre: keyof typeof tokens.color.dark, tema: Tema = 'dark'): string {
  return colores[tema][nombre]
}
