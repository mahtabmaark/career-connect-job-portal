# Career Connect - MySQL Full-Stack Project

Career Connect is a job portal designed for Candidates, Recruiters, and Administrators.

- **Candidates** can search and apply for jobs, upload resumes, and track their application status.
- **Recruiters** can post and manage jobs, review candidate applications and resumes, and update application statuses.
- **Administrators** can view platform statistics and summary metrics.

This project uses **MySQL as its database**.

## Folder Structure

```text
job-portal/
├── backend/                 Spring Boot REST API, JDBC, MySQL
├── frontend/                React, HTML, CSS, JavaScript, Bootstrap
├── database/                MySQL schema and initial admin setup
├── learning/
│   ├── jdbc-console/        Core Java + plain JDBC sample
│   └── servlet-jsp/         Servlet + JSP sample for Tomcat
├── README.md
└── CODE-WALKTHROUGH.md
```

## Required Software

- Java 17 or later
- Maven 3.6.3 or later
- MySQL Server 8.0.16 or later
- MySQL Workbench
- Node.js and npm
- Eclipse IDE for Enterprise Java and Web Developers
- Apache Tomcat 10.1 (for the Servlet/JSP demo)

## Step 1: MySQL Database Setup

1. Open MySQL Workbench.
2. Connect to your MySQL Server.
3. Open `database/schema.sql`.
4. Execute the complete SQL script.

This creates the `job_portal` database and the following tables:

- `users`
- `jobs`
- `applications`

The MySQL user must have permission to create the database and tables.

**Important:** Use a fresh or empty database. Do not replace an existing database schema without first creating a backup and planning the required migration.

## Step 2: Backend Setup

### Using Eclipse

1. Open Eclipse.
2. Select **File > Import > Maven > Existing Maven Projects**.
3. Browse to the project's `backend` folder.
4. Select the `pom.xml` file.
5. Finish the import.
6. Open `src/main/java/com/example/jobportal/JobPortalApplication.java`.
7. Right-click and select **Run As > Java Application**.

### Using PowerShell

Alternatively, open PowerShell inside the `backend` folder and execute:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/job_portal?serverTimezone=UTC'
$env:DB_USERNAME='root'
$env:DB_PASSWORD='your_mysql_password'
mvn spring-boot:run
```

Replace `your_mysql_password` with your actual MySQL password.

The backend API will run at:

**http://localhost:9090**

Keep the backend terminal running while using the frontend.

**Security Note:** Store database credentials in environment variables instead of hardcoding them in source code.

## Step 3: React Frontend Setup

Open another terminal inside the `frontend` folder.

If `.env.local` does not exist, copy `.env.example` and rename the copy to `.env.local`.

Make sure `.env.local` contains:

```env
VITE_API_BASE_URL=http://localhost:9090/api
```

Install the frontend dependencies:

```powershell
npm install
```

Start the frontend:

```powershell
npm run dev
```

The Vite terminal will display the website URL, usually:

**http://localhost:5173**

Make sure the Spring Boot backend is running before using the frontend.

### Deployment Configuration

For deployment:

- Set `VITE_API_BASE_URL` to the deployed backend API URL.
- Set `FRONTEND_ORIGIN` on the backend to the exact frontend origin.

The backend must allow the frontend origin through its CORS configuration.

## First Admin Account

Public registration supports Candidate and Recruiter roles only. An Administrator account must be created manually.

1. Register a normal account through the website.
2. Open MySQL Workbench.
3. Open `database/create-admin.sql`.
4. Replace the example email with your registered email address in lowercase.
5. Execute the SQL script.

The registered account will then have the ADMIN role.

Public signup cannot create an ADMIN account.

## Features

### Candidate Module

- Candidate registration and login.
- Search and browse available jobs.
- Apply for suitable jobs.
- Upload PDF or DOCX resumes.
- View submitted applications.
- Track application statuses.

### Recruiter Module

- Recruiter registration and login.
- Create new job postings.
- Edit existing job postings.
- Close job postings.
- View candidate applications.
- Review candidate resumes.
- Update application statuses.

### Admin Module

- Administrator login.
- View total users.
- View total jobs.
- View total applications.
- Access administrative summary information.

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/jobs` | Browse available jobs |
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | User login |
| GET | `/api/auth/me` | Get current session information |
| POST | `/api/auth/logout` | User logout |
| POST | `/api/jobs` | Create a job |
| POST | `/api/jobs/{id}/applications` | Apply for a job |
| GET | `/api/applications/mine` | View candidate applications |
| GET | `/api/recruiter/applications` | View recruiter applications |
| PATCH | `/api/applications/{id}/status` | Update application status |
| GET | `/api/admin/summary` | View admin statistics |

Write operations use the session-based CSRF token provided by the backend.

## JDBC Learning Module

The `learning/jdbc-console` folder contains a separate Core Java and JDBC demonstration.

To run it:

1. Import the folder into Eclipse as an Existing Maven Project.
2. Open `JobJdbcDemo.java`.
3. Run its `main()` method.

This example demonstrates:

- `DriverManager`
- `Connection`
- `PreparedStatement`
- `ResultSet`
- Try-with-resources
- MySQL database connectivity

Configure the required database environment variables before running it.

## Servlet and JSP Learning Module

The `learning/servlet-jsp` folder contains a separate Servlet and JSP demonstration.

Build the project:

```bash
mvn package
```

Deploy the generated WAR file:

```text
target/servlet-jsp-demo.war
```

Copy the WAR file into the `webapps` directory of Apache Tomcat 10.1.

Start Tomcat and open:

**http://localhost:8080/servlet-jsp-demo/jobs**

This is a separate Servlet/JSP learning application. Its Tomcat port is independent of the Spring Boot backend port `9090`.

## Code Walkthrough

For a detailed explanation of the project structure, backend files, frontend files, and request flow, refer to `CODE-WALKTHROUGH.md`.

## Production Deployment Notes

Before deploying the application publicly:

- Use HTTPS.
- Set `COOKIE_SECURE=true`.
- Store database credentials securely.
- Use a private and persistent directory for uploaded resumes.
- Configure the exact frontend origin in `FRONTEND_ORIGIN`.
- Configure backups, monitoring, and log retention.
- If the frontend and backend are hosted on different sites, configure `COOKIE_SAME_SITE=none` and use HTTPS for both.
- Keep the configured file upload limit in mind (5 MB).
- Uploaded resume files are stored outside the public web root.

Do not use development credentials or expose secrets in a public GitHub repository.

## Build Status and Verification

The following project builds were verified in the development environment:

- **Backend:** Maven package build passed; `target/job-portal-1.0.0.jar` was generated.
- **Frontend:** `npm install` and `npm run build` passed; production files were generated in `dist/`.
- **JDBC Console:** Maven package build passed.
- **Servlet/JSP:** Maven WAR build passed; `target/servlet-jsp-demo.war` was generated.

**Verification Note:** The backend, frontend, JDBC console, and Servlet/JSP modules have successfully passed their respective build checks. Further integration testing and production deployment verification are recommended before live use.

Refer to the Production Deployment Notes section above for deployment configuration.

---

**Career Connect – Java Full-Stack Job Portal**