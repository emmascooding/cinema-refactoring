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
## Run this command in a new terminal in order to have the showtime up to date
```bash
docker exec -it cinema-postgres psql -U postgres -d cinema -c "INSERT INTO showtime (showtime_id, show_date, price, start_time, movie_id, room_number) SELECT upper(gen_random_uuid()::text), CURRENT_DATE + 1 + (n % 5)::int, 70000, time '10:00' + (n * interval '2 hours'), movie_id, 101 + (n % 3)::int FROM (SELECT movie_id, row_number() OVER () AS n FROM movie) m;"
```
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
cd fastapi_service && pip install -r requirements-dev.txt && python -m pytest
```

## CI/CD
`.github/workflows/ci.yml` runs on every push/PR: Java tests + WAR, FastAPI tests, then Docker image builds.
