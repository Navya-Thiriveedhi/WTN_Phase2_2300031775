# Online Examination and Assessment System

A simple, beginner-friendly college capstone project built with **React (Vite + Bootstrap 5)** and **Spring Boot 3.2 (Java 21)** microservices.

## Architecture

### Supporting Applications
| App | Port | Purpose |
|---|---|---|
| `eureka-server` | `8761` | Service registry |
| `api-gateway` | `8090` | Single API entry point for React (CORS + Eureka routing) |

> Note: `api-gateway` uses port `8090` instead of `8080` so it does not clash with other local Java apps using `8080`.

### 6 Microservices
| Service | Port | Database | Swagger UI |
|---|---|---|---|
| `auth-service` | `8081` | `exam_auth_db` | http://localhost:8081/swagger-ui.html |
| `question-service` | `8082` | `exam_question_db` | http://localhost:8082/swagger-ui.html |
| `exam-service` | `8083` | `exam_exam_db` | http://localhost:8083/swagger-ui.html |
| `assessment-service` | `8084` | `exam_assessment_db` | http://localhost:8084/swagger-ui.html |
| `result-service` | `8085` | `exam_result_db` | http://localhost:8085/swagger-ui.html |
| `notification-service` | `8086` | `exam_notification_db` | http://localhost:8086/swagger-ui.html |

### Frontend
| App | Port | URL |
|---|---|---|
| `frontend` (React + Vite + Bootstrap) | `5173` | http://localhost:5173 |

### Kafka Event (1 event only)
- **Topic:** `exam-submitted`
- **Producer:** `assessment-service` (publishes when a student submits an exam or when faculty saves manual programming marks)
- **Consumers:**
  - `result-service` (calculates percentage + grade and saves/updates result)
  - `notification-service` (saves student and faculty notifications)

## All 8 Functional Modules
1. Student and Faculty Authentication (`ADMIN`, `FACULTY`, `STUDENT` roles, JWT + BCrypt)
2. Question Bank Management (Add, View, Edit, Delete)
3. MCQ and Programming Question Management (faculty marks programming answers manually; **student code is never executed**)
4. Examination Creation and Scheduling (`startTime`, `endTime`, `durationMinutes`)
5. Online Examination with Countdown Timer (auto-submits when time ends)
6. Automatic Answer Evaluation (MCQs checked on the server using internal endpoint `X-Internal-Key`)
7. Result Generation (via Kafka `exam-submitted` event)
8. Student Performance Analytics (total exams, average score, highest score, and 1 Chart.js bar chart)

## Important Rules Implemented
- **Correct answers never reach the student browser**: `QuestionService` returns `StudentQuestionDto` (no `correctOption` field) to students. `AssessmentService` fetches correct answers only server-to-server via `/api/questions/internal/by-ids` protected by `X-Internal-Key`.
- **One attempt per student**: Enforced by both a database unique constraint `UNIQUE (exam_id, student_id)` and an explicit check in `AssessmentManagementService`.

## Demo Logins
Demo passwords are no longer shown on the login page. Configure them via environment variables or properties (`demo.admin-password`, `demo.faculty-password`, `demo.student-password`) in `auth-service`.

| Role | Email | Property |
|---|---|---|
| Admin | `admin@exam.com` | `DEMO_ADMIN_PASSWORD` / `demo.admin-password` |
| Faculty | `faculty@exam.com` | `DEMO_FACULTY_PASSWORD` / `demo.faculty-password` |
| Student | `student@exam.com` | `DEMO_STUDENT_PASSWORD` / `demo.student-password` |

## Sharing via Cloudflare Quick Tunnel
1. Start the app locally (Vite runs on port `5173` and proxies `/api` to `http://localhost:8090`, with `.trycloudflare.com` allowed in `server.allowedHosts`).
2. Run:
   ```powershell
   cloudflared tunnel --url http://localhost:5173
   ```

## Production Deployment (Ubuntu 8 GB Azure VM + HTTPS)
See [AZURE_DEPLOY.md](AZURE_DEPLOY.md) for beginner step-by-step instructions using the production `docker-compose.yml` (Caddy HTTPS on ports 80/443 only, `.env` secrets, MySQL, Kafka, and Java memory limits for 8 GB RAM).

## Prerequisites
- Java 21
- Maven 3.9+ (or Maven Wrapper)
- Node.js 18+ (`npm.cmd` on Windows if PowerShell blocks `npm.ps1`)
- MySQL 8 running on `localhost:3306`
- Docker Desktop (to run Kafka cleanly)

## Step-by-Step Run Instructions

### 1. Create MySQL Databases (optional — services also auto-create them)
Run the SQL scripts in `sql/` inside MySQL Workbench or CLI:
- `sql/schema.sql` — creates all 6 databases and tables
- `sql/sample_questions.sql` — inserts 60 sample MCQs (`QuestionService` also seeds them automatically on first startup if empty)

Set your MySQL credentials in PowerShell before starting each service (replace with your password):
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```
(You can also edit `spring.datasource.password` in each service's `src/main/resources/application.yml`.)

### 2. Start Kafka with Docker Desktop
Open Docker Desktop, then run:
```powershell
docker compose up -d
```

### 3. Start Eureka Server and API Gateway
Open separate terminals from the project root:
```powershell
mvn -f eureka-server\pom.xml spring-boot:run
mvn -f api-gateway\pom.xml spring-boot:run
```
Wait until http://localhost:8761 opens.

### 4. Start All 6 Microservices
Open separate terminals (with `$env:DB_PASSWORD` set in each):
```powershell
mvn -f auth-service\pom.xml spring-boot:run
mvn -f question-service\pom.xml spring-boot:run
mvn -f exam-service\pom.xml spring-boot:run
mvn -f assessment-service\pom.xml spring-boot:run
mvn -f result-service\pom.xml spring-boot:run
mvn -f notification-service\pom.xml spring-boot:run
```

> If `mvn` is not in your PATH, use:
> `C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\apache-maven-3.9.6\bin\mvn.cmd`

### 5. Start the React Frontend
```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```
Open **http://localhost:5173** in your browser.

### 6. Run Unit Tests (JUnit + Mockito)
```powershell
mvn -f auth-service\pom.xml test
mvn -f question-service\pom.xml test
mvn -f exam-service\pom.xml test
mvn -f assessment-service\pom.xml test
mvn -f result-service\pom.xml test
mvn -f notification-service\pom.xml test
```

## Case Study Walkthrough (60-Question / 60-Minute Exam)
1. Open http://localhost:5173 and log in as **Faculty** (`faculty@exam.com`).
2. Open **Questions** — confirm all **60 sample MCQs** are loaded.
3. Open **Exams** — click **"Select 60 Sample MCQs (60 Min Case Study)"**, verify duration is `60` minutes, and click **Create & Schedule Exam**.
4. **Logout**, then log in as **Student** (`student@exam.com`).
5. Open **Take Exam** and click **Start Exam**.
   - Check the browser DevTools Network tab for `/api/exams/{id}/questions`: confirm `correctOption` is NOT present.
   - Answer questions while the `60:00` countdown timer runs.
6. Click **Finish & Submit Exam** (or let the timer hit `00:00` for auto-submit).
   - Return to **Take Exam**: confirm it now shows **Already Attempted**.
7. Open **Results** — see the auto-evaluated MCQ score, percentage, grade, and `PUBLISHED` status generated via Kafka `exam-submitted`.
8. Open **Analytics** — see total exams, average %, highest %, and the bar chart.
9. Open **Notifications** — confirm the Kafka notification arrived for both Student and Faculty.
