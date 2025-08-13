-- Create databases for the microservices
CREATE DATABASE email_ingestion;
CREATE DATABASE incident_management;

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE email_ingestion TO postgres;
GRANT ALL PRIVILEGES ON DATABASE incident_management TO postgres;

-- Switch to email_ingestion database and create initial schema
\c email_ingestion;

-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Switch to incident_management database and create initial schema
\c incident_management;

-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";