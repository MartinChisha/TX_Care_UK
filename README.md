# TX Care UK

Healthcare platform connecting verified professionals with clients across the UK.

## Layout

- `index.html` — public marketing page
- `backend/` — Spring Boot API
- `frontend/` — Vite, React, and TypeScript web app

Mobile is not part of this setup. The React app is the web client.

## Backend

Requires Java 21 and PostgreSQL.

Copy [backend/src/main/resources/application.properties.example](backend/src/main/resources/application.properties.example) to `application.properties` in the same folder, then set the database password and JWT secret. `application.properties` is gitignored.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The API listens on http://localhost:8080. Auth routes are under `/api/auth`.

## Frontend

```powershell
cd frontend
npm install
npm run dev
```

The Vite dev server proxies `/api` to http://localhost:8080.
