# Cinema ticket booking - JSP/Servlet, PostgreSQL, FastAPI

Layered Java web app (controller -> service -> repository -> JDBC) with a Python FastAPI
recommendation microservice.

## Requirements
- JDK 21, Maven 3.9+
- Tomcat 9 (javax.servlet) - or just Docker
- PostgreSQL 15+ (schema and seed data: `public.sql`)
- Python 3.10+ for the FastAPI service

## Run everything with Docker
```bash
docker compose up --build
```
- Web app: http://localhost:8080
- FastAPI docs: http://localhost:8000/docs

## For user login:
- username: longvu
- password: 1
## Configuration (environment variables)
| Variable | Purpose | Default |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | PostgreSQL connection (if `DB_URL` is unset, JNDI `jdbc/cinema` from `META-INF/context.xml` is used) | - |
| `FASTAPI_BASE_URL` | Recommendation service | `http://localhost:8000` |
| `CINEMA_ADMIN_USER`, `CINEMA_ADMIN_PASS` | Admin login | `admin` / `admin` |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Gmail SMTP (app password) for e-mails; optional | - |

## Tests
```bash
mvn clean verify                                   # Java: JUnit 5 + Mockito, JaCoCo report in target/site/jacoco
cd fastapi_service && pip fastapi_service/install -r requirements-dev.txt && python -m pytest
```

## CI/CD
`.github/workflows/ci.yml` runs on every push/PR: Java tests + WAR, FastAPI tests, then Docker image builds.
