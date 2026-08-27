#!/usr/bin/env node
/**
 * Genera tokens para web, core (TS/RN) y desktop (JavaFX CSS).
 * Ejecutar desde la raíz: npm run tokens:build
 */
import { readFileSync, writeFileSync, mkdirSync, cpSync, existsSync } from 'node:fs'
import { dirname, join, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = dirname(fileURLToPath(import.meta.url))
const raiz = resolve(__dirname, '../..')
const tokens = JSON.parse(readFileSync(join(__dirname, 'tokens.json'), 'utf8'))

const { dark, light } = tokens.color

function varsTema(tema, prefijo = '') {
  const c = tema === 'dark' ? dark : light
  return Object.entries(c)
    .map(([k, v]) => `  ${prefijo}--color-${k.replace(/([A-Z])/g, '-$1').toLowerCase()}: ${v};`)
    .join('\n')
}

const fontFace = `
@font-face {
  font-family: 'Inter';
  font-style: normal;
  font-weight: 400 500;
  font-display: swap;
  src: url('../../packages/design-tokens/fonts/Inter-Variable.woff2') format('woff2');
}
@font-face {
  font-family: 'Barlow Condensed';
  font-style: normal;
  font-weight: 500;
  font-display: swap;
  src: url('../../packages/design-tokens/fonts/BarlowCondensed-Medium.woff2') format('woff2');
}
`.trim()

const tokensCss = `/* Generado por packages/design-tokens — no editar a mano */
${fontFace}

:root,
[data-theme="dark"] {
${varsTema('dark')}
  --font-cifras: '${tokens.font.cifras}', sans-serif;
  --font-texto: '${tokens.font.texto}', sans-serif;
  --radius-sm: ${tokens.radius.sm};
  --radius-md: ${tokens.radius.md};
  --spacing-xs: ${tokens.spacing.xs};
  --spacing-sm: ${tokens.spacing.sm};
  --spacing-md: ${tokens.spacing.md};
  --spacing-lg: ${tokens.spacing.lg};
  --spacing-xl: ${tokens.spacing.xl};
}

[data-theme="light"] {
${varsTema('light')}
}

body {
  font-family: var(--font-texto);
  background: var(--color-fondo);
  color: var(--color-texto);
  margin: 0;
}
`

const tokensTs = `/** Generado por packages/design-tokens — no editar a mano */

export const tokens = ${JSON.stringify(tokens, null, 2)} as const

export type Tema = 'dark' | 'light'

export const colores = {
  dark: tokens.color.dark,
  light: tokens.color.light,
} as const

export function cssVar(nombre: keyof typeof tokens.color.dark, tema: Tema = 'dark'): string {
  const clave = nombre.replace(/([A-Z])/g, '-$1').toLowerCase()
  return colores[tema][nombre]
}
`

function cssJavaFx(tema) {
  const c = tema === 'dark' ? dark : light
  const lines = Object.entries(c).map(([k, v]) => {
    const cssKey = k.replace(/([A-Z])/g, '-$1').toLowerCase()
    return `-color-${cssKey}: ${v};`
  })
  return `.root {\n  ${lines.join('\n  ')}\n  -font-cifras: '${tokens.font.cifras}';\n  -font-texto: '${tokens.font.texto}';\n  -radius-sm: ${tokens.radius.sm};\n  -radius-md: ${tokens.radius.md};\n}\n`
}

// Salidas
const webCss = join(raiz, 'web/src/styles/tokens.css')
const coreTs = join(raiz, 'packages/core/src/tokens.ts')
const desktopDark = join(raiz, 'desktop/src/main/resources/tokens-dark.css')
const desktopLight = join(raiz, 'desktop/src/main/resources/tokens-light.css')

mkdirSync(dirname(webCss), { recursive: true })
mkdirSync(dirname(coreTs), { recursive: true })
mkdirSync(dirname(desktopDark), { recursive: true })

writeFileSync(webCss, tokensCss)
writeFileSync(coreTs, tokensTs)
writeFileSync(desktopDark, cssJavaFx('dark'))
writeFileSync(desktopLight, cssJavaFx('light'))

// Copiar fuentes desde @fontsource si están instaladas
const fontsDir = join(__dirname, 'fonts')
mkdirSync(fontsDir, { recursive: true })

const interSrc = join(__dirname, 'node_modules/@fontsource-variable/inter/files/inter-latin-wght-normal.woff2')
const barlowSrc = join(__dirname, 'node_modules/@fontsource/barlow-condensed/files/barlow-condensed-latin-500-normal.woff2')

if (existsSync(interSrc)) {
  cpSync(interSrc, join(fontsDir, 'Inter-Variable.woff2'))
}
if (existsSync(barlowSrc)) {
  cpSync(barlowSrc, join(fontsDir, 'BarlowCondensed-Medium.woff2'))
}

console.log('tokens:build OK')
console.log('  →', webCss)
console.log('  →', coreTs)
console.log('  →', desktopDark)
console.log('  →', desktopLight)
