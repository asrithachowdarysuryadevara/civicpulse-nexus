# CivicPulse Nexus - Reporting & Analytics Service (Milestone 4)

Port: `8087` · Database: MySQL `reporting_db` · Kafka consumer group: `civicpulse-reporting`.

## Start
1. Create the database: `CREATE DATABASE reporting_db;`
2. Ensure MySQL and Kafka are running.
3. Set `DB_USERNAME`, `DB_PASSWORD`, and optionally `KAFKA_BOOTSTRAP_SERVERS`.
4. From this folder run `.\mvnw.cmd spring-boot:run` if a Maven wrapper is present at the repository root, or `mvn spring-boot:run`.
5. Check `http://localhost:8087/actuator/health`.

## APIs
- `GET /api/reports/summary`
- `GET /api/reports/departments`
- `GET /api/reports/trend?days=7` (days 1–365)
- `POST /api/reports/feedback` body `{"rating":5,"comment":"Good service"}` (rating 1–5)
- `POST /api/reports/events/{eventType}` for manual event ingestion/testing
- `GET /api/reports/export` downloads a CSV report

## Event payloads
The service consumes JSON messages from `grievance-filed`, `grievance-escalated`, `grievance-resolved`, `application-submitted`, `certificate-issued`, and `welfare-disbursed`.
Common useful fields: `referenceId`, `department`, `amount`, `resolutionHours`, `withinSla`.
The reporting service also exposes the event-ingestion endpoint above for integration tests and systems that have not yet been wired to Kafka.

## Notes
This project uses the existing CivicPulse MySQL convention and Spring Boot 4.2 / Java 25 baseline. It intentionally does not replace the other milestone databases or downgrade the existing services.
