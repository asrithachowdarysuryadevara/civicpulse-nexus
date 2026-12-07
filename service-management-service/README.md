# Service Management Service

## Project Overview
A standalone Spring Boot application for managing citizen service applications. It supports application registration, status tracking, document verification, and SLA monitoring.

## Technologies Used
- Java
- Spring Boot
- Spring Data JPA
- MySQL
- Maven
- HTML, CSS, JavaScript
- Postman
- Git and GitHub

## Features
- Register new service applications.
- View all applications.
- Search applications by ID.
- Update application status.
- Verify or reject document status.
- Check SLA status.
- Manage applications through a web interface.

## Application Workflow
`SUBMITTED → VERIFIED → APPROVED → ISSUED`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/applications` | Create application |
| GET | `/api/applications` | Get all applications |
| GET | `/api/applications/{id}` | Get application by ID |
| PATCH | `/api/applications/{id}/status` | Update status |
| PATCH | `/api/applications/{id}/document` | Verify document |
| GET | `/api/applications/{id}/sla` | Check SLA |

## Configuration
- Application port: `8083`
- MySQL database: `civic_service_db`
- MySQL port: `3306`
- Web interface: `http://localhost:8083/`

Configure `DB_USERNAME` and `DB_PASSWORD` environment variables before running the application.

## How to Run

1. Create the MySQL database `civic_service_db`.
2. Configure database credentials using environment variables.
3. Open the project terminal.
4. Run:

`.\mvnw.cmd spring-boot:run`

5. Open `http://localhost:8083/` in your browser.

## Testing
REST APIs were tested using Postman, including successful requests, invalid status transitions, and not-found responses.

## Author
Developed as part of Milestone 2.
