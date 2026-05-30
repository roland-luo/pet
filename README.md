# Pet Platform Monorepo

This repository is managed as a lightweight monorepo. One Git history tracks both applications while each stack keeps its own native tooling.

## Structure

```text
pet/
  frontend/   uni-app + Vue 3 + Vite + TypeScript mini program
  backend/    Java 17 + Spring Boot + MySQL API
  scripts/    shared local development helpers
```

## Common Commands

Run from the repository root:

```bash
npm run dev:frontend
npm run dev:backend
npm run check
npm run build
```

Focused commands:

```bash
npm run frontend:type-check
npm run frontend:build:h5
npm run frontend:build:mp-weixin
npm run backend:test
npm run backend:package
```

## Local Development

- Frontend H5 runs on `http://localhost:5174`.
- Backend API runs on `http://localhost:8080`.
- Swagger UI is available at `http://localhost:8080/swagger-ui.html`.
- Frontend H5 proxies `/api` to the backend through Vite.

The backend dev script uses these defaults, which can be overridden with environment variables:

```bash
PET_DB_URL=jdbc:mysql://127.0.0.1:3306/pet_platform?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai
PET_DB_USERNAME=pet_user
PET_DB_PASSWORD=pet_pass
```

Create the MySQL database before starting the backend if it does not exist:

```sql
CREATE DATABASE pet_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Flyway will create tables and seed demo data on first startup.

## Monorepo Rules

- Keep a single `.git` directory at the repository root.
- Do not create nested Git repositories inside `frontend/` or `backend/`.
- Keep frontend dependencies and scripts in `frontend/package.json`.
- Keep backend dependencies and build configuration in `backend/pom.xml`.
- Put cross-project docs and helper scripts at the repository root.
