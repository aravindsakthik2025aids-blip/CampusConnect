# CampusConnect

CampusConnect lets students discover and register for campus events and lets organizers manage their events.

## Run locally

### 1. Prepare MySQL

Start MySQL and create the database:

```sql
CREATE DATABASE campusconnect;
```

By default the backend connects to `jdbc:mysql://localhost:3306/campusconnect` as `root` with an empty password. To use different settings, define `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in your environment. Keep real credentials out of this project.

### 2. Start the backend

Open a terminal in `campusconnect-backend` and run:

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080/api`.

### 3. Start the frontend

Serve the project root using VS Code Live Server or another static HTTP server, then open `index.html` through that server. The pages call the backend at `http://localhost:8080`; opening the HTML files directly is not supported.

To allow organizer accounts, set `ORGANIZER_SIGNUP_CODE` in the backend environment before starting it. Organizer sign-up is disabled when the variable is unset.

## Pages

- `index.html`: browse and search events
- `event-details.html`: view an event and register as a student
- `my-registrations.html`: view and cancel registrations
- `organizer-dashboard.html`: manage organizer events
- `create-event.html`: create an event
- `signup.html` and `login.html`: create an account or sign in

The database schema is created and updated by Hibernate during local development. Before public deployment, configure restrictive CORS origins, database credentials, and appropriate database migrations.
