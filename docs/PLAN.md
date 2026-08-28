# App de pádel — Plan de ejecución v0

Estado: borrador para corregir juntos. Última edición: 26/08/2026.

## 1. Decisiones cerradas

- Qué es: marketplace de reservas de canchas de pádel + panel SaaS para complejos. 100% gratis para el jugador. Arranque en Mar del Plata.
- Usuarios: jugador (amateur y competitivo) y administrador de complejo.
- Alcance v0: varios complejos desde el arranque. El jugador busca, reserva, cancela y ve sus reservas. El complejo administra canchas, horarios, precios y bloqueos.
- Identificación: login con Google para jugadores y administradores. El rol lo da la base, no el login.
- Monorepo con un solo backend y dos clientes que cubren todo (jugador + complejo), construidos a la par, pantalla por pantalla.
- Backend: Spring Boot 3 + JPA/Hibernate + MySQL.
- Clientes: JavaFX (escritorio) y Vite + React (web, mobile-first, PWA para el QR). Después React Native reutilizando la lógica.
- Repo: `https://github.com/joaquinSanchezUtn/apppadel.maxi`, rama principal `main`.
- Regla de avance: no se pasa a v1 hasta que v0 supere el test fuerte (sección 7).
- Pendientes: nombre comercial del proyecto, club piloto (cuántas canchas, fecha objetivo), identidad visual (hay borrador: fondo oscuro, azul cancha, Barlow Condensed para cifras + Inter para texto).

## 2. Monorepo

```
apppadel.maxi/
├── backend/          Spring Boot 3, Java 21, JPA/Hibernate, MySQL 8, Flyway, springdoc-openapi
├── desktop/          JavaFX 21, cliente de la API, Maven
├── web/              Vite + React + TypeScript, React Router, TanStack Query
├── packages/core/    TypeScript: tipos de la API generados, cliente HTTP, reglas compartidas
├── mobile/           (después) Expo + React Native, consume packages/core
└── docs/             este plan, progreso, api/openapi.json, registro de decisiones
```

El contrato entre backend y clientes es el OpenAPI que publica Spring (springdoc). Se exporta a `docs/api/openapi.json` y de ahí se generan los tipos TypeScript (openapi-typescript) y el cliente Java (openapi-generator). Si cambia la API, cambian los dos clientes solos: es lo que hace viable construirlos a la par.

## 3. Modelo de dominio v0

| Entidad | Campos clave | Notas |
|---|---|---|
| Complejo | nombre, dirección, zona, teléfono, horaApertura, horaCierre, duracionTurnoMin, diasAnticipacion, slug | duración 60 o 90 según el complejo; diasAnticipacion default 14 |
| Cancha | complejo, nombre, techada, activa | |
| PrecioFranja | cancha, diaSemana, horaDesde, horaHasta, precio | "modificar precios" del documento |
| Turno | cancha, inicio, fin, estado (LIBRE / RESERVADO / BLOQUEADO), precio, version | se generan por adelantado (ej. 30 días), uno por cancha y horario |
| Bloqueo | cancha o complejo entero, desde, hasta, motivo, diaSemana si es recurrente | pasa los turnos afectados a BLOQUEADO |
| Jugador | googleSub, nombre, email, teléfono, strikes | strikes se usa recién en v1 |
| Reserva | turno, jugador, estado (CONFIRMADA / CANCELADA / AUSENTE), precio, creadaEn, canceladaEn | AUSENTE se usa recién en v1 |
| Administrador | jugador, complejo | un jugador puede administrar un complejo; en v0 se carga a mano |

Por qué materializar Turno en vez de calcularlo al vuelo: la grilla es una consulta directa, el estado vive en un solo lugar, la lista de espera de v1 cuelga del turno, y la reserva se vuelve una operación atómica.

Anti doble reserva (requisito del documento y núcleo del test fuerte):

1. Dentro de una transacción: `UPDATE turno SET estado = 'RESERVADO' WHERE id = ? AND estado = 'LIBRE'`. Si afecta 0 filas, la API responde 409 y no se crea la reserva.
2. `@Version` en Turno como segunda red (optimistic locking).
3. Índice único en `reserva(turno_id, activa)` con `activa = 1` para confirmadas y `NULL` para canceladas, así el mismo turno puede volver a reservarse después de una cancelación pero nunca dos veces a la vez.
4. Test: 100 hilos intentan reservar el mismo turno; exactamente 1 confirmada.

## 4. Pantallas v0 y su API

Diez pantallas. Cada una sigue el mismo ciclo: endpoint con test → React → JavaFX → paridad.

| # | Pantalla | Usuario | API |
|---|---|---|---|
| 18 | Login con Google | ambos | `POST /auth/google {idToken}` → JWT con rol |
| 1 | Home: fecha → complejos con disponibilidad | jugador | `GET /complejos?fecha=` |
| 2 | Complejo: grilla canchas × horarios | jugador | `GET /complejos/{slug}/grilla?fecha=` |
| 3 | Confirmar reserva | jugador | `POST /reservas {turnoId}` → 201 / 409 |
| 4 | Reserva confirmada | jugador | `GET /reservas/{id}` |
| 5 | Mis reservas y cancelar | jugador | `GET /me/reservas`, `DELETE /reservas/{id}` |
| 12 | Ingreso admin | complejo | mismo login; el JWT trae rol ADMIN y complejoId |
| 15 | Configuración: canchas, horarios, duración, precios | complejo | `PUT /admin/complejos/{id}`, CRUD `/admin/canchas`, `/admin/precios` |
| 14 | Grilla editable: bloqueos fijos y puntuales | complejo | `POST` / `DELETE /admin/bloqueos` |
| 13 | Hoy: reservas del día por cancha | complejo | `GET /admin/complejos/{id}/dia?fecha=` |

Google en cada cliente: en web, Google Identity Services y el backend verifica el idToken. En JavaFX, Google bloquea webviews embebidas, así que va navegador del sistema + redirect a localhost con PKCE; es la pantalla más laboriosa del lado escritorio.

## 5. Orden de ejecución

Paso 0 — Base, sin pantallas
- Monorepo armado, backend esqueleto, MySQL en Docker, Flyway con el modelo de la sección 3, generación de turnos, seed (2 complejos, 3 canchas, precios), OpenAPI publicado y exportado, generación de tipos TS y cliente Java, web y desktop arrancando con un "hola" contra la API.
- Test: generación de turnos y update atómico de reserva, ya con el test de 100 hilos.

Paso 1 — Pantalla 2, grilla en solo lectura. Es el corazón visual: acá se aplica la identidad.
Paso 2 — Pantalla 18, login con Google en web y en JavaFX.
Paso 3 — Pantallas 3 y 4, reservar. Repetir el test de concurrencia de punta a punta, con los dos clientes contra la misma base.
Paso 4 — Pantalla 5, mis reservas y cancelación.
Paso 5 — Pantalla 1, home con varios complejos por fecha.
Paso 6 — Admin: 12 rol, 15 configuración, 14 bloqueos, 13 hoy. Un bloqueo tiene que verse en la grilla del jugador al instante.
Paso 7 — Test fuerte y piloto.

Cada paso se cierra con: API con test, React funcionando, JavaFX funcionando, paridad entre ambos, y nada de lo anterior roto.

## 6. Reglas de negocio v0 (definidas)

- Turnos de 90 minutos, fijos para todos los complejos en v0, con grilla alineada a la hora de apertura (8:00, 9:30, 11:00…).
- Horario por defecto 8:00 a 23:00, configurable por complejo: diez turnos por cancha y día.
- Anticipación: cada complejo define cuántos días hacia adelante se puede reservar; 14 por defecto. Fuera de ese rango la API responde 400.
- Cancelación: el jugador puede cancelar hasta 24 h antes del inicio; después, no desde la app (en v0 no hay penalidad).
- Reservas activas: sin límite por jugador, pero no pueden solaparse en el tiempo; un turno superpuesto a otra reserva activa del mismo jugador se rechaza con 409.
- Turnos pasados o en curso: no reservables. Se puede reservar hasta el minuto exacto de inicio.
- Hora del servidor en America/Argentina/Buenos_Aires; todo cálculo de "pasado" y de plazos se hace en el backend, nunca en el cliente.
- La grilla se ve sin login; el login con Google aparece recién al reservar.
- Tema: oscuro por defecto, claro si el usuario lo elige. Grilla por cancha en móvil, matriz completa en escritorio.

## 7. Test fuerte v0 (criterios de salida)

1. Concurrencia: 100 intentos simultáneos sobre el mismo turno, en test unitario y contra MySQL real (Testcontainers): 1 confirmada, 99 con 409.
2. Grilla: refleja bloqueos, precios por franja y turnos pasados; lo que ve el jugador coincide con lo que ve el admin.
3. Cancelación: libera el turno y respeta el plazo.
4. Seguridad: token inválido rechazado; un jugador solo ve sus reservas; un admin solo su complejo.
5. Paridad: cada pantalla v0 hace lo mismo en React y en JavaFX contra la misma base.
6. Piloto real: N semanas en el club, X reservas, cero choques, y el dueño deja de contestar WhatsApp para esos turnos.

## 8. Después de v0 (solo titulares; se planifican cuando v0 pase el test)

- v1: perfil con strikes y penalizaciones, lista de espera por turno (Queue), directorio de profesores y reserva de clases, notificaciones (email primero, push en PWA después), banners de sponsors, historial de partidos con el contador de puntos.
- v2: resultados validados por ambos jugadores, ranking local, torneos, seña con Mercado Pago vía webhooks.
- v3: tienda con compra real y comisiones, membresías de profesores, app móvil en React Native sobre packages/core.
