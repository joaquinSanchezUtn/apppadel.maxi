# apppadel.maxi

Marketplace de reservas de canchas de pádel + panel SaaS para complejos. Arranque en Mar del Plata.

- `backend/` — Spring Boot 3, Java 21, JPA/Hibernate, MySQL 8, Flyway, springdoc-openapi
- `desktop/` — JavaFX 21, cliente de la API
- `web/` — Vite + React + TypeScript
- `packages/core/` — tipos de la API generados, cliente HTTP, reglas compartidas
- `docs/` — plan, progreso, contrato OpenAPI exportado

Plan y estado: `docs/PLAN.md` y `docs/PROGRESO.md`.

## Levantar el entorno (Paso 0)

Requisitos: Java 21, Maven 3.9+, Node 20+, Docker.

```bash
# 1. Variables de entorno
cp .env.example .env
# Completar MYSQL_ROOT_PASSWORD y MYSQL_PASSWORD

# 2. Base de datos
cp .env.example .env
docker compose up -d

# Si el backend no conecta (Access denied), el volumen tiene credenciales viejas:
# docker compose down -v && docker compose up -d

# 3. Backend (desde backend/)
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export SPRING_DATASOURCE_USERNAME=padel
export SPRING_DATASOURCE_PASSWORD=padel
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 4. Web (desde la raíz)
npm install
npm run dev:web

# 5. Desktop (desde desktop/)
mvn javafx:run
```

Exportar y regenerar el contrato OpenAPI:

```bash
npm run api:export    # requiere backend corriendo
npm run api:generate  # tipos TS + cliente Java
```
