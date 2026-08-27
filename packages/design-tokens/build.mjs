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

function kebab(s) {
  return s.replace(/([A-Z])/g, '-$1').toLowerCase()
}

function varsColorTema(tema) {
  const c = tema === 'dark' ? dark : light
  return Object.entries(c)
    .map(([k, v]) => `  --color-${kebab(k)}: ${v};`)
    .join('\n')
}

function varsComunes() {
  const lines = []
  for (const [k, v] of Object.entries(tokens.opacidad)) {
    lines.push(`  --opacidad-${kebab(k)}: ${v};`)
  }
  for (const [k, v] of Object.entries(tokens.tipografia.tamano)) {
    lines.push(`  --fuente-${kebab(k)}: ${v}px;`)
  }
  lines.push(`  --fuente-inter: '${tokens.tipografia.familia.inter}', sans-serif;`)
  lines.push(`  --fuente-barlow: '${tokens.tipografia.familia.barlow}', sans-serif;`)
  lines.push(`  --line-height-inter: ${tokens.tipografia.lineHeight.inter};`)
  lines.push(`  --line-height-barlow: ${tokens.tipografia.lineHeight.barlow};`)
  for (const [k, v] of Object.entries(tokens.espaciado)) {
    lines.push(`  --espacio-${k}: ${v}px;`)
  }
  for (const [k, v] of Object.entries(tokens.radio)) {
    lines.push(`  --radio-${k}: ${v}px;`)
  }
  lines.push(`  --borde-ancho: ${tokens.borde.ancho}px;`)
  lines.push(`  --transicion-rapida: ${tokens.transicion.rapida};`)
  lines.push(`  --toque-minimo: ${tokens.toque.minimo}px;`)
  lines.push(`  --toque-fila-desktop: ${tokens.toque.filaDesktop}px;`)
  return lines.join('\n')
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

const comunes = varsComunes()

const tokensCss = `/* Generado por packages/design-tokens — no editar a mano */
${fontFace}

:root,
[data-theme="dark"] {
${varsColorTema('dark')}
${comunes}
}

[data-theme="light"] {
${varsColorTema('light')}
}

body {
  font-family: var(--fuente-inter);
  font-size: var(--fuente-cuerpo);
  line-height: var(--line-height-inter);
  background: var(--color-fondo);
  color: var(--color-texto);
  margin: 0;
  transition: background-color var(--transicion-rapida), color var(--transicion-rapida);
}
`

const tokensTs = `/** Generado por packages/design-tokens — no editar a mano */

export const tokens = ${JSON.stringify(tokens, null, 2)} as const

export type Tema = 'dark' | 'light'

export const colores = {
  dark: tokens.color.dark,
  light: tokens.color.light,
} as const

export function colorToken(nombre: keyof typeof tokens.color.dark, tema: Tema = 'dark'): string {
  return colores[tema][nombre]
}
`

function cssJavaFx(tema) {
  const c = tema === 'dark' ? dark : light
  const colorLines = Object.entries(c).map(([k, v]) => `-color-${kebab(k)}: ${v};`)
  const opacityLines = Object.entries(tokens.opacidad).map(([k, v]) => `-opacidad-${kebab(k)}: ${v};`)
  const fontLines = Object.entries(tokens.tipografia.tamano).map(
    ([k, v]) => `-fuente-${kebab(k)}: ${v}px;`,
  )
  const spaceLines = Object.entries(tokens.espaciado).map(([k, v]) => `-espacio-${k}: ${v}px;`)
  const radiusLines = Object.entries(tokens.radio).map(([k, v]) => `-radio-${k}: ${v}px;`)

  return `.root {
  ${[...colorLines, ...opacityLines, ...fontLines, ...spaceLines, ...radiusLines].join('\n  ')}
  -fuente-inter: '${tokens.tipografia.familia.inter}';
  -fuente-barlow: '${tokens.tipografia.familia.barlow}';
  -borde-ancho: ${tokens.borde.ancho}px;
  -transicion-rapida: ${tokens.transicion.rapida};
  -toque-minimo: ${tokens.toque.minimo}px;
  -toque-fila-desktop: ${tokens.toque.filaDesktop}px;
}
`
}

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
