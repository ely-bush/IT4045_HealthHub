# IT4045_HealthHub

## Setup
Install MySQL.

Create the database:

CREATE DATABASE health_hub;
Configure your database password within application.yaml.

Run the application. Flyway will create all tables automatically.

To sign in, go to http://localhost:8080/login.html. The patient portal tabs display records for the signed-in user.

The legacy administrative CRUD dashboard is available at http://localhost:8080/index.html.
