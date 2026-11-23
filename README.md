# CivicPulse Nexus

### Smart Citizen Grievance Redressal System

CivicPulse Nexus is a web-based citizen grievance management system designed to simplify complaint registration, tracking, department assignment, and resolution. It provides a centralized platform for managing citizen complaints with SLA monitoring and automatic escalation.

## Features

- Citizen registration and management
- Grievance registration and tracking
- Automatic department assignment
- Grievance status management
- Officer assignment
- Grievance history tracking
- SLA monitoring
- Automatic and manual grievance escalation
- Dashboard with grievance statistics
- REST API integration between microservices

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Database |
| React.js | Frontend development |
| Vite | Frontend development server |
| JavaScript | Frontend logic |
| HTML & CSS | User interface |
| Maven | Backend build management |
| Git & GitHub | Version control |

## Project Architecture

The project consists of two backend microservices and one frontend application.

1. **Citizen Service** – Handles citizen registration and citizen information.
2. **Grievance Service** – Manages grievances, assignments, status updates, SLA monitoring and escalation.
3. **React Frontend** – Provides the user interface for citizens and administrators.

## Project Structure

```text
civicpulse-nexus/
│
├── citizen-service/
│   └── src/
│
├── grievance-service/
│   └── grievance-service/
│       └── src/
│
├── frontend/
│   └── src/
│       ├── api/
│       └── components/
│
├── database/
│   └── setup.sql
│
└── README.md
```

## Prerequisites

Install the following software:

- Java JDK
- MySQL Server
- Node.js and npm
- Git
- Visual Studio Code (recommended)

## Database Setup

1. Start MySQL Server.
2. Open MySQL Workbench.
3. Create the databases:

```sql
CREATE DATABASE civic_citizen_db;
CREATE DATABASE civic_grievance_db;
```

4. Configure your database credentials using environment variables.

## Backend Setup

### 1. Citizen Service

Open a terminal in the `citizen-service` folder.

Set the database environment variables in PowerShell:

```powershell
$env:DB_USERNAME = "your_mysql_username"
$env:DB_PASSWORD = "your_mysql_password"
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Citizen Service runs on:

`http://localhost:8081`

### 2. Grievance Service

Open another terminal in:

`grievance-service/grievance-service`

Set the same database environment variables and run:

```powershell
.\mvnw.cmd spring-boot:run
```

Grievance Service runs on:

`http://localhost:8082`

## Frontend Setup

Open a terminal in the `frontend` folder.

Install dependencies:

```powershell
npm install
```

Start the development server:

```powershell
npm run dev
```

Open the application:

`http://localhost:5173`

## API Documentation

Swagger UI is available for both backend services:

- Citizen Service: `http://localhost:8081/swagger-ui.html`
- Grievance Service: `http://localhost:8082/swagger-ui.html`

## Main Application Modules

- Dashboard
- Citizen Management
- Grievance Management
- Grievance Details
- Department Assignment
- SLA Monitoring and Escalation

## Testing

Backend tests can be executed using:

```powershell
.\mvnw.cmd test
```

Run this command separately inside each backend service folder.

## Future Enhancements

- Citizen login and authentication
- Role-based access control
- Email and SMS notifications
- Advanced analytics and reporting
- Deployment to a cloud platform

## Author

Asritha Suryadevara

## License

This project is developed for academic and learning purposes.
