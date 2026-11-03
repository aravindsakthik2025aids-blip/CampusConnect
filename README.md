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

## Deploy to Render Free + Neon Free

The root `Dockerfile` builds the Spring Boot application and packages the frontend pages into the same app. Render serves the website and API from one HTTPS domain; local development can continue using MySQL.

1. Create a Neon Free PostgreSQL project. Copy its connection host, database name, username, and password; keep these private.
2. In Neon’s connection details, use the PostgreSQL JDBC URL format:
   `jdbc:postgresql://HOST/DATABASE?sslmode=require`
3. In Render, create a **Blueprint** from this GitHub repository and select the `render.yaml` file. Choose the free instance.
4. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `ORGANIZER_SIGNUP_CODE` in the Render service environment. Set `DB_URL` to the Neon JDBC URL and use Neon’s matching username/password. `DB_DRIVER` is configured by the Blueprint.
5. Deploy and open the generated Render HTTPS URL. The event list and API are served by the same app.

The free Render service sleeps after inactivity and can take around a minute to wake. Neon Free also scales its database to zero when idle. The hosted database is separate from local MySQL, so local accounts/events are not automatically copied. The generated URL is accessible to anyone who has it; the app does not currently have site-wide mentor-only access protection. Keep secrets in provider environment settings, not source control, and do not enter payment details. If either provider asks for payment information, stop and do not continue.

## Pages

- `index.html`: browse and search events
- `event-details.html`: view an event and register as a student
- `my-registrations.html`: view and cancel registrations
- `organizer-dashboard.html`: manage organizer events
- `create-event.html`: create an event
- `signup.html` and `login.html`: create an account or sign in

The database schema is created and updated by Hibernate during local development. Before public deployment, configure restrictive CORS origins, database credentials, and appropriate database migrations.
