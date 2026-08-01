# Frontend Added

A React frontend has been added inside the `frontend` folder.

## New Pages

- Registration page: `http://localhost:5173/register`
- Login page: `http://localhost:5173/login`
- Forgot password page: `http://localhost:5173/forgot-password`
- Protected dashboard after login: `http://localhost:5173/dashboard`

## Run Backend

```bash
cd backend
./mvnw spring-boot:run
```

Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

## Run Frontend

```bash
cd frontend
npm install
npm run dev
```

## Backend Change Made

CORS was enabled in `SecurityConfig.java` for local frontend ports `5173` and `5174`.
