# CivicPulse Nexus

### Smart Citizen Grievance Redressal and Governance Management System

CivicPulse Nexus is a microservices-based governance platform that brings citizen management, grievance redressal, public-service applications, welfare delivery, budget tracking, and reporting/analytics into one application. The project is developed incrementally across four milestones.

## Project milestones

### Milestone 1 – Citizen and Grievance Management

- Citizen registration and citizen information management.
- Grievance registration, tracking, and status updates.
- Department assignment and officer assignment.
- Grievance history and dashboard statistics.
- SLA monitoring and automatic/manual escalation.
- React frontend for citizen and grievance workflows.

### Milestone 2 – Public Service Application Management

- Submit and manage public-service applications.
- Track application and document-verification statuses.
- Support service/certificate processing workflows.
- Maintain application data in a separate service and database.

### Milestone 3 – Welfare and Budget Management

- Manage welfare schemes and beneficiary enrolment.
- Evaluate beneficiary eligibility and maintain enrolment status.
- Record welfare disbursements.
- Manage department budgets and expenses.
- Use Kafka-based messaging for welfare/budget event integration.

### Milestone 4 – Reporting and Analytics

- Introduce a dedicated Reporting Service.
- Consume reporting events from Kafka topics.
- Provide governance KPI summary, department statistics, and grievance trends.
- Accept citizen feedback ratings (1–5).
- Export department report data as CSV.
- Add an Analytics dashboard page to the React frontend with KPI cards and charts.

> Kafka-based reporting depends on producers publishing the expected topic names and payload fields. The reporting service also exposes event-ingestion endpoints for direct API testing. Verify producer-to-consumer event flow as part of the end-to-end demo.

## Architecture and services

| Service | Responsibility | Port |
|---|---|---:|
| Citizen Service | Citizen registration and information | 8081 |
| Grievance Service | Grievance lifecycle, assignment, SLA and escalation | 8082 |
| Service Management Service | Public-service applications and certificate workflows | 8083* |
| Welfare Service | Welfare schemes, beneficiaries and disbursements | 8084 |
| Budget Service | Department budgets and expenses | 8085 |
| Reporting Service | KPIs, department analytics, trends, feedback and CSV export | 8087 |
| React frontend (Vite) | User interface and dashboards | 5173 |

*The service-management application configuration in this project does not explicitly set a port; Spring Boot's default is 8080 unless overridden by an environment/configuration setting. Confirm the effective port when starting it.*

## Technology stack

- **Backend:** Java, Spring Boot, Spring Web, Spring Data JPA, Hibernate, Maven
- **Messaging:** Apache Kafka
- **Database:** MySQL
- **Frontend:** React, Vite, JavaScript, HTML and CSS
- **API testing/documentation:** Postman, Springdoc/Swagger where configured
- **Version control:** Git and GitHub

## Repository structure

```text
civicpulse-nexus/
├── citizen-service/
├── grievance-service/
│   └── grievance-service/
├── service-management-service/
├── welfare-service/
├── budget-service/
├── reporting-service/
├── frontend/
├── database/
├── MILESTONE_4_SETUP_AND_TESTING.md
└── README.md
```

## Prerequisites

Install and configure:

- JDK compatible with the project's Spring Boot version
- MySQL Server
- Apache Kafka (and its required broker dependencies/configuration)
- Node.js and npm
- Git
- Postman (recommended for API testing)

Use the Maven wrapper (`mvnw.cmd`) included in each backend service if Maven is not installed globally.

## Database setup

Create the databases in MySQL. The names below match the service configuration files:

```sql
CREATE DATABASE IF NOT EXISTS civic_citizen_db;
CREATE DATABASE IF NOT EXISTS civic_grievance_db;
CREATE DATABASE IF NOT EXISTS civic_service_db;
CREATE DATABASE IF NOT EXISTS welfare_db;
CREATE DATABASE IF NOT EXISTS budget_db;
CREATE DATABASE IF NOT EXISTS reporting_db;
```

Set database credentials in each PowerShell terminal before starting the relevant service. Do not commit real credentials to GitHub:

```powershell
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
$env:KAFKA_BOOTSTRAP_SERVERS = "localhost:9092"
```

Some services also support database URL overrides through their environment variables (for example `WELFARE_DB_URL`, `BUDGET_DB_URL`, and `REPORTING_DB_URL`). Check the relevant `src/main/resources/application.yml` or `application.yaml` before changing connection settings.

## Running the backend services

Open a separate PowerShell terminal for each service. Set the required environment variables in each terminal, then run the Maven wrapper from that service's directory.

### Citizen Service

```powershell
cd citizen-service
.\mvnw.cmd spring-boot:run
```

Base URL: `http://localhost:8081`

### Grievance Service

```powershell
cd grievance-service\grievance-service
.\mvnw.cmd spring-boot:run
```

Base URL: `http://localhost:8082`

### Service Management Service

```powershell
cd service-management-service
.\mvnw.cmd spring-boot:run
```

### Welfare Service

```powershell
cd welfare-service
.\mvnw.cmd spring-boot:run
```

Base URL: `http://localhost:8084`

### Budget Service

```powershell
cd budget-service
.\mvnw.cmd spring-boot:run
```

Base URL: `http://localhost:8085`

### Reporting Service

Start Kafka and MySQL first, then:

```powershell
cd reporting-service
.\mvnw.cmd spring-boot:run
```

Base URL: `http://localhost:8087`

Additional Milestone 4 setup and Postman examples are documented in [MILESTONE_4_SETUP_AND_TESTING.md](MILESTONE_4_SETUP_AND_TESTING.md).

## Running the frontend

Open another PowerShell terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser. The Analytics page is available through the frontend navigation when the reporting service is running.

## Milestone 4 Reporting API

Base URL: `http://localhost:8087`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/reports/summary` | Retrieve governance KPI summary |
| GET | `/api/reports/departments` | Retrieve department statistics |
| GET | `/api/reports/trend?days=7` | Retrieve daily grievance trend data |
| POST | `/api/reports/feedback` | Submit citizen feedback (rating 1–5) |
| GET | `/api/reports/export` | Download department report as CSV |

The reporting service also has event-ingestion endpoints for validating metrics directly. See `MILESTONE_4_SETUP_AND_TESTING.md` for request bodies and expected responses.

## Testing

Run tests separately in each backend service directory:

```powershell
.\mvnw.cmd test
```

For API validation, start the required services and use the Postman requests documented in the milestone setup guide. A successful compile or unit test does not by itself confirm the complete Kafka producer-to-consumer workflow; verify that workflow with real events before the final demonstration.

## Main application modules

- Citizen Management
- Grievance Management and Grievance Details
- Department and Officer Assignment
- SLA Monitoring and Escalation
- Public Service Applications
- Welfare Schemes and Beneficiary Management
- Welfare Disbursement
- Department Budget and Expense Management
- Governance Analytics and Reporting

## Author

Asritha Suryadevara

## License

This project is developed for academic and learning purposes.
