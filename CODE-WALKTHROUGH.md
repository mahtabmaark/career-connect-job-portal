# How a Request Works

1. In `frontend/src/App.jsx`, the user fills out a form. The `call()` function uses `fetch()` to send the API URL, JSON headers/body, and `credentials: 'include'`. The credentials option allows the browser session cookie to be sent along with the request.

2. Spring Boot receives the request through `JobController`, `AuthController`, or `ApplicationController`, depending on the URL and HTTP method. `@RequestBody` converts JSON into a Java record; `@RequestParam` reads query string parameters; and `@PathVariable` reads an ID from the URL.

3. `AuthInterceptor` checks the role stored in the session. If the user does not have the required Candidate, Recruiter, or Admin permission, the server returns a 401 or 403 response.

4. The controller passes prepared SQL statements and separate parameters to `JdbcTemplate`. The `?` placeholder prevents user input from becoming part of an SQL command.

5. MySQL returns the requested rows, which are sent back to the browser as a JSON response. When React state is updated, the page renders again.

## Backend Files

- `JobPortalApplication.java`: Uses `@SpringBootApplication` for component scanning and server startup. The `main` method is the Java entry point.
- `AuthController.java`: Handles registration, login, logout, and current-user (`me`) routes. User roles come from the database; registration is limited to Candidate and Recruiter roles. Emails are trimmed and converted to lowercase to create unique accounts. After login, `userId` and `role` are stored in the session.
- `PasswordUtil.java`: Generates a random salt, hashes passwords using PBKDF2-HMAC-SHA256, and performs constant-time comparison during login.
- `AuthInterceptor.java`: Verifies the session-bound CSRF token for write operations. It checks authentication for APIs other than public job browsing and enforces the ADMIN role for admin routes.
- `CsrfController.java`: Generates a cryptographically random token, stores it in the session, and provides it to the UI.
- `WebConfig.java`: Allows the selected frontend origin to access `/api/**` through CORS. It allows credentials because the login session cookie is required.
- `JobController.java`: Provides public active-job searches and allows recruiters to create, edit, and close their own jobs. `@Valid` performs field validation.
- `ApplicationController.java`: Handles candidate resume uploads, candidate/recruiter application views, recruiter status updates, and recruiter-only resume downloads. Uploaded files are stored in a private directory using randomly generated disk filenames.
- `AiController.java`: Sends resume and job text to a Spring AI `ChatClient` prompt and returns the model output as a JSON response.
- `AdminController.java`: Provides counts accessible only to administrators.
- `application.properties`: Reads database and API secrets from environment variables. It configures upload limits, cookie flags, session timeout, connection pool, and CORS origin.
- `database/schema.sql`: Creates the MySQL database, tables, constraints, and indexes. `application.properties` configures the MySQL JDBC URL and environment-based credentials.

## Frontend Files

- `index.html`: Defines the browser document, page title, root `<div>`, and JavaScript entry point.
- `main.jsx`: Mounts React into `#root` and imports Bootstrap CSS and local styles.
- `App.jsx`: Uses component state (`useState`) to store form data, login information, and server responses. `useEffect` loads initial data. Event handlers send fetch requests, while JSX defines forms, cards, and dashboards.
- `style.css`: Contains additional CSS rules for the project. Bootstrap classes such as `container`, `row`, `btn`, and `form-control` provide responsive layouts and controls.

## Where the Listed Technologies Are Used

- **Core Java/JDBC:** Backend utilities, controllers, database access, and `learning/jdbc-console`.
- **MySQL:** `database/schema.sql`.
- **Servlets/JSP:** Separate Tomcat module.
- **Spring Boot + Spring AI:** `backend`.
- **HTML/CSS/JavaScript/Bootstrap/React:** `frontend`.