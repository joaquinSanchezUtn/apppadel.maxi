# Datos de complejos para el seed de desarrollo

Tres complejos reales de Mar del Plata para cargar la grilla. Datos relevados el 27/08/2026 desde Google Maps, ATC (alquilatucancha) y las páginas de los clubes. Lo que no pudo verificarse está marcado; los precios son estimados y los reemplaza el panel del complejo en el Paso 6.

## Cómo cargarlo

- Archivo destino: `backend/src/main/resources/seed/complejos-dev.json`, con el JSON de abajo tal cual.
- Se carga solo en perfil `dev` mediante un `CommandLineRunner` idempotente (si el slug ya existe, no vuelve a insertar). Nunca como migración Flyway.
- Después de insertar complejos, canchas y precios, se corre la generación de turnos para `diasAnticipacion` días desde hoy.
- Para ver todos los estados en la grilla, el seed agrega además: dos reservas confirmadas en distintos complejos, un bloqueo puntual (hoy, un turno) y un bloqueo recurrente (todos los martes de 8:00 a 9:30 en una cancha), y una reserva a nombre del jugador de prueba `jugador-dev`.
- Los campos `fuente` y `verificar` son informativos: el loader los ignora.

Ver JSON en `backend/src/main/resources/seed/complejos-dev.json`.

## Qué está verificado y qué no

| Complejo | Dirección y teléfono | Horario | Canchas | Anticipación | Precios |
|---|---|---|---|---|---|
| World Pádel Center MDQ | Verificado (Google, ATC, sitio del club) | Verificado, ajustado a la grilla | Verificado: 4, techadas, Blindex y sintético, con luz (ATC y Facebook del club) | Verificado: 6 días (política publicada en ATC) | Estimado |
| La Masia | Verificado (Google) | Verificado, ajustado a la grilla | Según reseñas: 6, techadas | No publicada | Estimado |
| Kongo Padel | Verificado (Google) | Verificado: 24 h | Según directorio de 2024: 3 | No publicada | Estimado |

Referencia de precios: no encontré tarifas publicadas de Mar del Plata para 2026; la única cifra comparable que apareció es de La Plata, alrededor de $30.000 por 90 minutos en cancha con luz. Los $28.000 / $34.000 son un placeholder con esa escala.

## Decisión pendiente: el cierre a medianoche

Dos de los tres cierran a las 00:00 y el tercero abre 24 h. Con turnos fijos de 90 minutos desde las 8:00, el último turno arranca 21:30 y termina 23:00, y queda una hora muerta hasta el cierre real. Opciones:

1. Aceptar el hueco (lo que hace este seed: cierre 23:00). Simple, pero pierde el turno de la noche, que es el más demandado.
2. Permitir que `horaCierre` pase la medianoche (por ejemplo "00:30") y que el turno de 23:00 a 00:30 exista. Toca el modelo: el turno pertenece al día en que empieza, y la generación y la consulta de la grilla tienen que contemplar que `fin` cae al día siguiente.

**Preferencia del producto:** opción 2 como parte del Paso 1.
