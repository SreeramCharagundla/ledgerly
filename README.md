# Ledgerly

Monorepo for a Splitwise-style app.

- `frontend/` Angular 18 app
- `backend/` Spring Boot API
- `db/` SQL and data seeds
- `docker-compose.yml` local services (Postgres, Redis)

## Quickstart

- Backend: `./mvnw spring-boot:run` (in `backend/`)
- Frontend: `ng serve -o` (in `frontend/`)
- DB: `docker compose up -d`
