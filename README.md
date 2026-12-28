# Audit Request Tracker

## Prerequisites
JDK 17+, Maven 3.9+, Node.js 20+. The first build needs internet access to download dependencies.

## Run
    cd backend && mvn spring-boot:run          # http://localhost:8080, H2 file in backend/data
    cd frontend && npm install && npm run dev  # http://localhost:5173

## Test
    cd backend && mvn test
    cd frontend && npm test

## MySQL or PostgreSQL (optional)
Create an empty database named `audits`, set `DB_USERNAME` and `DB_PASSWORD` (and `DB_URL` if not local), then:

    mvn spring-boot:run -Dspring-boot.run.profiles=mysql     # or postgres

Hibernate creates the schema. `db/schema-postgres.sql` is a reference copy.

Verified locally with MySQL; automated tests use in-memory H2.

## API
    curl -X POST localhost:8080/api/audits -H 'Content-Type: application/json' -d '{"url":"https://example.com"}'
    curl 'localhost:8080/api/audits?status=PENDING&page=0&size=10&sort=createdAt,desc'
    curl localhost:8080/api/audits/1
    curl -X PATCH localhost:8080/api/audits/1/status -H 'Content-Type: application/json' -d '{"status":"IN_PROGRESS"}'

Errors look like `{"message":"...","fieldErrors":{"url":"..."}}` (400, 404, 409).

## Design
Controller (HTTP) → service (rules) → repository (data). The audit stub sits behind the `AuditStub`
interface so a real auditor can replace it without changing the controller.

## Edge cases handled
- Empty list and empty filter result (backend and frontend tests cover the empty list).
- Blank, malformed, non-http, credential-bearing and over-long URLs.
- Duplicates, including differences in scheme/host case or a lone trailing slash.
- Invalid and concurrent status changes.
- Bad page, size, sort or status parameters.
- A page emptying after a status change; late responses overwriting newer ones.

## Trade-offs
- IN_PROGRESS cannot move to FAILED, following the brief's listed transitions.
- The summary is computed at creation and describes only the URL text.
- URLs are limited to 700 characters so MySQL can index them. MySQL's default collation also treats paths
  differing only by case as duplicates.
- `ddl-auto=update` keeps setup short; production would use migrations.
- No authentication (JWT was left out).

## Extras
- Swagger UI: http://localhost:8080/swagger-ui.html
- CSV export of the filtered list: `GET /api/audits/export?status=PENDING`
- Docker (backend and MySQL): `DB_PASSWORD=choose_one docker compose up --build`
- GitHub Actions runs the backend tests on every push.
