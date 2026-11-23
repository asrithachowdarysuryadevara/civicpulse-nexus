
-- CivicPulse Nexus - Milestone 1 Database Setup

-- 1. Create application user
CREATE USER civic_user WITH PASSWORD 'civic_pass';

-- 2. Create separate databases for each microservice
CREATE DATABASE civic_citizen_db OWNER civic_user;
CREATE DATABASE civic_grievance_db OWNER civic_user;

-- 3. Grant permissions
GRANT ALL PRIVILEGES ON DATABASE civic_citizen_db TO civic_user;
GRANT ALL PRIVILEGES ON DATABASE civic_grievance_db TO civic_user;

-- Tables will be created automatically by Hibernate
