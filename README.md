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

From the project root, run:

```powershell
.\campusconnect-backend\mvnw.cmd -f .\campusconnect-backend\pom.xml spring-boot:run
```

The API listens on `http://localhost:8080/api`.

### 3. Start the frontend

In VS Code, right-click the root `index.html` and choose **Open with Live Server**. The frontend automatically connects to the backend on port `8080` when served from localhost. Do not open the page using a `file://` URL; use Live Server or another HTTP server.

The API base URL is set in `js/config.js`. For a deployed frontend and backend on separate hosts, set `window.CAMPUSCONNECT_API_BASE_URL` there to the backend API URL, including `/api`.

The backend permits localhost frontend origins by default. To configure allowed origins, set `CAMPUSCONNECT_CORS_ALLOWED_ORIGINS` to a comma-separated list of origin patterns (scheme, host, and optional port; no paths), for example `https://campus.example.edu`.

To allow organizer accounts, set `ORGANIZER_SIGNUP_CODE` in the backend environment before starting it. Organizer sign-up is disabled when the variable is unset.

## Deploy to Railway

The root `Dockerfile` builds the Spring Boot application and packages the frontend pages into the same app. The hosted app serves the website and API from one Railway domain; local development can still use Live Server.

1. Create a Railway project from this GitHub repository and add a MySQL service.
2. In the application service, set these variables using Railway's reference picker for the MySQL service:
   - `DB_URL`: `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}`
   - `DB_USERNAME`: `${{MySQL.MYSQLUSER}}`
   - `DB_PASSWORD`: `${{MySQL.MYSQLPASSWORD}}`
   - `ORGANIZER_SIGNUP_CODE`: choose a private organizer invitation code
3. Generate a public domain for the application service. Railway supplies `PORT`; the app listens on that port and binds to the externally reachable interface.
4. Open the generated HTTPS domain. The event list should load from the same app domain.

The generated domain is accessible to anyone who has it; this app does not currently have site-wide mentor-only access protection. Do not put real student data in a public demo. Configure database credentials and invitation codes only as Railway variables, never in source control.

## Pages

- `index.html`: browse and search events
- `event-details.html`: view an event and register as a student
- `my-registrations.html`: view and cancel registrations
- `organizer-dashboard.html`: manage organizer events
- `create-event.html`: create an event
- `signup.html` and `login.html`: create an account or sign in

The database schema is created and updated by Hibernate during local development. Before public deployment, configure restrictive CORS origins, database credentials, and appropriate database migrations.
