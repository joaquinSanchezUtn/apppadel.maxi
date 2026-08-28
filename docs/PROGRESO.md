# Progreso

Paso actual: 1 (grilla del complejo, pantalla 2)
Hecho:
- Paso 0 cerrado: backend, core, web hola, desktop hola, tests (31 OK)
- Fase A Paso 1: design-tokens, temas web/desktop, reglas RN, plan §6 definido
- Fase C (backend): migración V2 (slug, dias_anticipacion, cierre_dia_siguiente, cierre nocturno),
  `Complejo.cierreDe`/`minutosDeJornada`, `GeneradorTurnosService` sin guard de medianoche,
  `GET /complejos/{slug}/grilla?fecha=` pública (GrillaService/GrillaController), `Clock` AR,
  `SesionActual`/`SesionAnonima`/`SesionDesarrollo`, seed dev por `seed/complejos-dev.json`
  (3 complejos MDQ, idempotente por slug, escenarios E1-E5), 59 tests verdes (incluye
  concurrencia y MockMvc+Testcontainers de la grilla)
Falta:
- Fase C: pantalla 2 en React (web) y JavaFX (desktop) contra la misma base (`{slug}`)
- Verificador conforme a paridad de las tres capas antes de cerrar el paso 1
Cómo retomar: implementar la vista Grilla en `packages/core` (hook + estado) y pintarla en
web y JavaFX contra `GET /complejos/{slug}/grilla`, según docs/PLAN.md pantalla 2
