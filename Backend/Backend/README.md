# DANPSS — Digital Alumni Networking & Placement Support System

A **complete, production-level Java MVC backend** using Servlets, JSP, JDBC, and MySQL.
No Spring Boot. No frameworks. Pure Java EE.

---

## Tech Stack

| Layer       | Technology                     |
|-------------|--------------------------------|
| Language    | Java 11+                       |
| Web Layer   | Servlets 4.0 + JSP 2.3 + JSTL |
| Database    | MySQL 8.0                      |
| JDBC        | mysql-connector-java 8.0.33    |
| Server      | Apache Tomcat 9.x / 10.x      |
| Frontend    | Bootstrap 5.3 + Font Awesome 6 |
| Build Tool  | Maven 3.x                      |

---

## Project Structure

```
DANPSS/
├── pom.xml
├── database/
│   └── schema.sql                  ← Full MySQL schema + seed data
└── src/main/
    ├── java/com/danpss/
    │   ├── model/                  ← POJOs (User, Student, Alumni, Job, Internship, Application, Mentorship)
    │   ├── dao/                    ← JDBC data access (UserDAO, StudentDAO, AlumniDAO, JobDAO, InternshipDAO, ApplicationDAO, MentorshipDAO)
    │   ├── controller/             ← Servlets (Register, Login, Logout, Student, Alumni, Job, Application, Mentorship, Recommendation, Officer)
    │   ├── util/                   ← DBConnection, PasswordUtil, ValidationUtil, RecommendationService
    │   └── filter/                 ← AuthFilter (role-based access control)
    └── webapp/
        ├── index.jsp               ← Public landing page
        ├── css/danpss.css
        ├── js/danpss.js
        └── WEB-INF/
            ├── web.xml
            └── jsp/
                ├── common/         ← login, register, header, footer, job-detail, post-job, error pages
                ├── student/        ← dashboard, profile, jobs, internships, applications, mentors, recommendations
                ├── alumni/         ← dashboard, profile, my-jobs, my-internships, mentorships
                └── officer/        ← dashboard, students, alumni-list, jobs, reports, manage-applications
```

---

## Setup Instructions

### 1. Prerequisites

- JDK 11+
- Maven 3.6+
- MySQL 8.0
- Apache Tomcat 9.x

### 2. Database Setup

```sql
-- Run the schema file
mysql -u root -p < database/schema.sql
```

This creates:
- `danpss_db` database
- All 8 tables with proper FK relationships
- 4 dashboard views
- Seed data (admin + placement officer accounts)

### 3. Configure Database Connection

Edit `src/main/java/com/danpss/util/DBConnection.java`:

```java
private static final String URL      = "jdbc:mysql://localhost:3306/danpss_db?useSSL=false&serverTimezone=Asia/Kolkata";
private static final String USER     = "root";       // your MySQL username
private static final String PASSWORD = "yourpassword"; // your MySQL password
```

### 4. Build the WAR

```bash
cd DANPSS
mvn clean package
```

This generates `target/DANPSS.war`.

### 5. Deploy on Tomcat

```bash
cp target/DANPSS.war $TOMCAT_HOME/webapps/
$TOMCAT_HOME/bin/startup.sh
```

### 6. Access the Application

```
http://localhost:8080/DANPSS/
```

---

## Default Login Credentials

| Role             | Email                  | Password     |
|------------------|------------------------|--------------|
| Placement Officer| officer@danpss.com     | Officer@123  |
| Admin            | admin@danpss.com       | Admin@123    |

> **Note:** These use SHA-256 stored in the DB. Register new student/alumni via the UI.

---

## URL Routes

### Public
| URL                          | Description              |
|------------------------------|--------------------------|
| GET `/`                      | Landing page             |
| GET `/login`                 | Login page               |
| POST `/login`                | Authenticate             |
| GET `/register?role=student` | Student registration form|
| GET `/register?role=alumni`  | Alumni registration form |
| POST `/register`             | Process registration     |
| GET `/logout`                | Logout + session destroy |

### Student (`/student/*`) — STUDENT role only
| URL                           | Description                    |
|-------------------------------|--------------------------------|
| GET `/student/dashboard`      | Dashboard + KPIs               |
| GET/POST `/student/profile`   | View / update profile          |
| GET `/student/jobs`           | Browse active jobs             |
| GET `/student/internships`    | Browse active internships      |
| GET `/student/applications`   | My applications                |
| GET `/student/mentors`        | Find mentors + my mentorships  |
| GET `/student/recommendations`| AI-matched recommendations     |

### Alumni (`/alumni/*`) — ALUMNI role only
| URL                           | Description                    |
|-------------------------------|--------------------------------|
| GET `/alumni/dashboard`       | Dashboard                      |
| GET/POST `/alumni/profile`    | View / update profile          |
| GET `/alumni/jobs`            | My posted jobs                 |
| GET `/alumni/internships`     | My posted internships          |
| GET/POST `/alumni/mentorships`| Manage mentorship requests     |

### Officer (`/officer/*`) — OFFICER / ADMIN only
| URL                           | Description                    |
|-------------------------------|--------------------------------|
| GET `/officer/dashboard`      | KPI dashboard + record placement|
| GET `/officer/students`       | Manage all students            |
| GET `/officer/alumni`         | View all alumni                |
| GET `/officer/jobs`           | All jobs + internships         |
| GET `/officer/reports`        | Analytics reports (4 views)    |
| POST `/officer/user-status`   | Activate/deactivate user       |
| POST `/officer/record-placement`| Record student placement     |

### Jobs & Internships
| URL                               | Description                |
|-----------------------------------|----------------------------|
| GET `/job/list`                   | All active jobs            |
| GET `/job/detail?id=`             | Job detail + apply         |
| GET/POST `/job/new`               | Post new job               |
| GET/POST `/job/edit?id=`          | Edit job                   |
| POST `/job/close`                 | Close job                  |
| GET `/internship/detail?id=`      | Internship detail + apply  |
| GET/POST `/internship/new`        | Post internship            |

### Applications
| URL                               | Description                    |
|-----------------------------------|--------------------------------|
| POST `/application/apply`         | Student applies                |
| POST `/application/withdraw`      | Student withdraws              |
| GET `/application/manage`         | Officer views applicants       |
| POST `/application/status`        | Officer updates status         |

### Mentorship
| URL                               | Description                    |
|-----------------------------------|--------------------------------|
| POST `/mentorship/request`        | Student requests mentor        |
| POST `/mentorship/review`         | Student leaves review          |

---

## Database Schema Overview

```
users ─┬─ students ──── applications
       ├─ alumni ─────── mentorships ──── students
       │               └ (posted_by) ─── jobs / internships
       └─ placement_officers

placement_records ── students
notifications ──── users
```

### Views (for reports)
- `vw_placed_by_dept` — placement % per department
- `vw_avg_package_by_dept` — avg/max/min package per department
- `vw_top_companies` — top hiring companies
- `vw_application_funnel` — APPLIED → SHORTLISTED → INTERVIEW → OFFERED

---

## Recommendation System (Rule-Based)

**Scoring (max 100 pts):**

| Rule                    | Points |
|-------------------------|--------|
| Skill overlap           | 0–40   |
| CGPA ≥ minimum          | 20     |
| Graduation year match   | 20     |
| Department eligible     | 20     |

Only opportunities scoring **≥ 30** are shown.
Results are sorted by score descending.

---

## Security

- **Session-based auth** — `HttpSession` with 30-min timeout
- **Role-based filter** — `AuthFilter` intercepts all protected URLs
- **Password hashing** — SHA-256 + random salt (replace with BCrypt for production)
- **PreparedStatement** — all SQL uses parameterised queries (no SQL injection)
- **XSS prevention** — `<c:out>` in JSP + `ValidationUtil.sanitize()`
- **CSRF** — consider adding CSRF tokens for forms in production
- **Cache headers** — `no-cache` on protected pages

---

## Session 6 — Recommendation Algorithm

See `RecommendationService.java`. The engine:
1. Fetches all active jobs/internships from DB
2. Scores each against the student's profile using 4 rules
3. Filters out scores < 30
4. Returns sorted list (highest match first)

No ML or external API required — pure Java rule logic.

---

## Known Limitations / TODO for Production

- [ ] Replace SHA-256 with BCrypt (`org.mindrot:jbcrypt`)
- [ ] Add CSRF token support
- [ ] File upload for resume (use Apache Commons FileUpload)
- [ ] Email notifications (JavaMail API)
- [ ] Replace `DriverManager` with connection pool (Apache DBCP2 or HikariCP)
- [ ] Add pagination to large tables
- [ ] Add input rate limiting
- [ ] HTTPS enforcement

---

*Built for academic purposes — DANPSS MVC Backend v1.0.0*
