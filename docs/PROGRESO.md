# Progreso

Paso actual: 0 (base, sin pantallas) — casi cerrado
Hecho:
- base del repo (plan, reglas, subagentes)
- raíz monorepo: workspaces, Docker MySQL, scripts npm
- backend: Spring Boot 4 + Flyway V1 + dominio + generación turnos + reserva atómica + seed dev + GET /health (31 tests OK, incl. 100 hilos con Testcontainers)
- packages/core: tipos OpenAPI + cliente fetch
- web: Vite React pantalla hola
- desktop: JavaFX pantalla hola
Falta verificar en vivo:
- MySQL local con credenciales de .env.example (si falla: `docker compose down -v`)
- backend dev + `npm run api:export` + hola React/JavaFX contra API viva
Cómo retomar: levantar stack según README, confirmar /health, luego avisar para marcar Paso 1
