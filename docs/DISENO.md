# Guía visual v0 — apppadel.maxi

Fuente de verdad de lo visual. Se implementa desde `packages/design-tokens` y se aplica igual en web (React), escritorio (JavaFX) y móvil (React Native). Ninguna vista usa un color, tamaño, radio o fuente que no esté acá.

## 1. Principios

- Oscuro por defecto, claro opcional. Los dos temas tienen exactamente los mismos tokens semánticos; cambiar de tema es cambiar valores, nunca componentes.
- Flat: sin sombras, sin degradados, bordes de 1px. La jerarquía la dan el tamaño de las cifras y el acento, no los efectos.
- Cifras grandes en Barlow Condensed (horas, precios, números de día, KPIs). Todo lo demás en Inter.
- Un solo acento: azul cancha. Naranja solo para "rival" en el marcador (v1). Lima solo para "tu reserva" y para lo positivo.
- Los estados no interactivos (ocupado, bloqueado, pasado) se expresan con opacidad, nunca con un gris nuevo.
- Un turno se lee en un vistazo: hora grande a la izquierda, precio o estado a la derecha.

## 2. Tokens de color

| Token | Oscuro | Claro | Uso |
|---|---|---|---|
| fondo | #0A0E14 | #F4F6F9 | fondo de pantalla y de ventana |
| superficie | #131A24 | #FFFFFF | filas, celdas, cards, chips inactivos |
| superficieSeleccion | #1A2740 | #EAF1FF | fila o celda seleccionada |
| borde | #1F2A38 | #E1E6EE | bordes de 1px |
| texto | #F2F5F9 | #0A0E14 | texto principal y cifras |
| textoSecundario | #8B97A8 | #5B6778 | etiquetas, subtítulos, horas de la matriz |
| acento | #2D6BE0 | #2D6BE0 | botón primario, chip y día activos, borde de selección |
| acentoTexto | #6EA3FF | #1F55C2 | texto azul sobre fondo o superficie |
| sobreAcento | #FFFFFF | #FFFFFF | texto sobre acento |
| sobreAcentoSuave | #DCE8FF | #DCE8FF | etiqueta chica sobre acento |
| positivo | #B8F534 | #5E9A00 | "tu reserva", victorias |
| rival | #FF7A1F | #E8650F | marcador, equipo rival (v1) |
| sobreRival | #0A0E14 | #FFFFFF | texto sobre rival |
| error | #FF5C5C | #D42F2F | mensajes de error |

Opacidades: `atenuado` 0.5 para ocupado y bloqueado; `pasado` 0.35 para turnos pasados o en curso.

## 3. Tipografía

- Inter 400 y 500: texto, etiquetas, botones, chips.
- Barlow Condensed 500: horas, precios, números de día, marcador, KPIs.
- Los `.ttf` viven en `packages/design-tokens/fonts/` y se cargan desde ahí en los tres clientes; sin CDN en producción.

| Token | Fuente | Tamaño | Uso |
|---|---|---|---|
| display | Barlow | 64 | KPI de perfil (v1) |
| cifraGrande | Barlow | 44 | marcador (v1) |
| hora | Barlow | 22 | hora de inicio en la fila de turno |
| numeroDia | Barlow | 20 | número en la tira de días |
| precio | Barlow | 18 | precio en fila y en celda de matriz |
| horaMatriz | Barlow | 18 | columna de horas en escritorio |
| titulo | Inter 500 | 15 | nombre del complejo, títulos de pantalla |
| cuerpo | Inter 400 | 13 | texto general, botones (500) |
| etiqueta | Inter 400 | 12 | chips, estados, subtítulos |
| micro | Inter 400 | 11 | "a HH:mm", etiqueta de día; es el mínimo permitido |

Interlineado 1.0 para Barlow, 1.4 para Inter. Sin mayúsculas forzadas.

## 4. Espaciado, radios, bordes

- Escala de espaciado, base 4: 4, 6, 8, 12, 16, 24, 32.
- Padding de pantalla: 14 en web y React Native, 16 a 24 en escritorio.
- Separación entre filas y entre celdas: 6. Entre bloques de pantalla: 12.
- Radios: `chip` 10 (tira de días), `control` 12 (filas, celdas, botones), `card` 16 (ventana, cards), `pill` 999 (chips de cancha, navegación de fecha).
- Borde: 1px con el token `borde` en los tres clientes. La selección usa 1px de `acento`.
- Área mínima de toque 44 en web y React Native. Filas de escritorio: alto mínimo 40.
- Transiciones: 150 ms en cambios de selección y de tema. Nada más se anima en v0.

## 5. Íconos

- Web: `lucide-react`. React Native: `lucide-react-native`. JavaFX: Ikonli con el pack Feather, que es la misma familia visual.
- Tamaño 16 en controles, 12 dentro de etiquetas de estado. Color `textoSecundario` salvo indicación.
- Usados en v0: `chevron-left`, `chevron-right`, `sun`, `moon`, `lock`, `home` (cancha techada), `calendar`, `x`, `refresh-cw`.

## 6. Componentes de la pantalla 2 (grilla)

Nombres iguales en web y React Native; en JavaFX el mismo nombre con sufijo `Vista`.

Header: flecha atrás (16, `textoSecundario`), nombre del complejo en `titulo`, debajo en `micro` con `textoSecundario`: zona, cantidad de canchas y horario.

TiraDias: scroll horizontal, un chip por día desde hoy hasta hoy + anticipación. Chip inactivo: `superficie`, borde 1px, radio `chip`, etiqueta en `micro` con `textoSecundario` y número en `numeroDia` con `texto`. Chip activo: fondo `acento`, etiqueta en `sobreAcentoSuave`, número en `sobreAcento`. El primero dice "Hoy"; los demás, día abreviado en español (Vie, Sáb).

ChipsCanchas: scroll horizontal, radio `pill`, texto "Cancha N · X libres" en `etiqueta`. Inactivo: `superficie` con borde. Activo: `acento` con `sobreAcento`. Con cero libres: texto en `textoSecundario`. Cancha techada: ícono `home` a la izquierda del nombre.

ListaTurnos, una fila por turno, radio `control`, padding 10 por 12, alto mínimo 44:

| Estado | Fondo | Borde | Izquierda | Derecha | Tocable |
|---|---|---|---|---|---|
| libre | superficie | borde | hora en `hora` + "a HH:mm" en `micro` secundario | precio en `precio` con `texto` | sí |
| seleccionado | superficieSeleccion | acento | igual; "a HH:mm" en `acentoTexto` | precio en `acentoTexto` | sí (deselecciona) |
| tu reserva | superficie | positivo | igual | "Tu reserva" en `etiqueta` 500, `positivo` | no |
| ocupado | superficie, opacidad atenuado | borde | igual | "Ocupado" en `etiqueta` secundario | no |
| bloqueado | superficie, opacidad atenuado | borde | igual | ícono `lock` 12 + "Bloqueado" | no |
| pasado | superficie, opacidad pasado | borde | igual | precio en `precio` | no |

BotonReservar: fijo abajo, ancho completo, fondo `acento`, texto `cuerpo` 500 en `sobreAcento`, radio `control`, alto 44. Texto "Reservar HH:mm · $ precio". Aparece solo con selección, con la transición de 150 ms.

Estados de pantalla:
- Cargando: esqueletos con `superficie` en el lugar de la tira, los chips y cinco filas.
- Sin libres en el día: la lista muestra "No quedan turnos hoy" en `cuerpo` y un botón secundario "Ver mañana" (borde `borde`, texto `acentoTexto`).
- Error: mensaje en `error` con botón "Reintentar" (ícono `refresh-cw`).
- Complejo inexistente: pantalla centrada "No encontramos ese complejo" con botón a la home.

Pantalla "Próximamente": título, resumen del turno elegido (cancha, día, hora, precio) en una card `superficie` radio `card`, y botón secundario "Volver a la grilla".

## 7. Matriz de escritorio (JavaFX)

- Barra superior: nombre y subtítulo del complejo a la izquierda; navegación de fecha al centro como `pill` con `chevron-left`, "Hoy, jue 27 ago" en `etiqueta` 500 y `chevron-right`, acotada al rango de anticipación; toggle de tema a la derecha (`sun` / `moon`).
- Cuadrícula: primera columna de horas en `horaMatriz` con `textoSecundario`, ancho 56; una columna por cancha con encabezado "Cancha N" en `etiqueta` secundario y el ícono `home` si es techada. Separación 6.
- Celdas: radio `control`, padding 8, texto centrado, mismos seis estados y mismos tokens que la fila de ListaTurnos: libre con precio en `precio`; seleccionado fondo `acento` con precio en `sobreAcento`; tu reserva borde `positivo` con "Tu reserva"; ocupado y bloqueado fondo `superficie` sin borde, opacidad atenuado; pasado opacidad pasado.
- Botón "Reservar Cancha N · HH:mm · $ precio" abajo a la derecha, mismos tokens que BotonReservar. Abre el diálogo "Próximamente", que conserva la selección al cerrarse.

## 8. Mapeo por cliente

Web (`web/src/styles/tokens.css`, generado): variables CSS con el nombre del token en kebab-case, agrupadas por tema: `[data-theme="dark"] { --color-fondo: #0A0E14; … }` y `[data-theme="light"] { … }`. Tipografía, espaciado y radios como `--fuente-hora`, `--espacio-12`, `--radio-control`. El atributo `data-theme` va en `<html>`; el valor elegido se guarda en el cliente y por defecto es dark.

React Native (`packages/core/src/tokens.ts`, generado): `export const tokens = { dark: { color: {…} }, light: { color: {…} }, tipografia: {…}, espaciado: {…}, radio: {…}, opacidad: {…} }`. Los `StyleSheet` se construyen desde ahí. Nada del DOM.

JavaFX (`desktop/src/main/resources/tokens-dark.css` y `tokens-light.css`, generados): looked-up colors en `.root` con el nombre del token: `.root { -color-fondo: #0A0E14; -color-superficie: #131A24; … }`. Las clases de componente (`.fila-turno`, `.fila-turno.seleccionado`, `.celda`, `.chip-dia.activo`, `.boton-primario`) viven en un `componentes.css` común que solo referencia looked-up colors, así el cambio de tema es intercambiar la hoja de tokens. Fuentes con `Font.loadFont` desde los mismos `.ttf`; Barlow por `-fx-font-family: "Barlow Condensed"`.

## 9. Criterios de verificación visual

1. Ningún hex, tamaño de fuente ni radio literal en componentes de web, React Native o JavaFX; solo tokens.
2. Los seis estados de turno se ven distintos entre sí en los dos temas y en los dos clientes actuales.
3. Con la misma fecha y el mismo complejo, web y desktop muestran el mismo estado turno por turno.
4. Cambiar de tema con la grilla cargada no cambia nada más que colores.
5. Texto mínimo 11; área de toque mínima 44 en web.
