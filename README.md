# EmployeeHub – Employee Management System

A full-stack Employee Management System developed using **Java Spring Boot, React, and MySQL**. EmployeeHub provides a centralized platform for managing employees, departments, attendance, leave requests, salary records, and workforce reports.

## Features

### 1. Authentication and Authorization
- Secure user authentication using JWT.
- Password encryption using BCrypt.
- Role-based access control (ADMIN, HR, EMPLOYEE).
- Admin-controlled user registration and approval.
- Login and logout functionality.
- Forgot password and password reset using OTP verification.
- Single-use password reset tokens.

### 2. Employee Management
- Add, view, update, and delete employee records.
- Search, filter, and sort employees.
- Manage employee information and salary details.

### 3. Department Management
- Create and manage departments.
- Assign employees to departments.
- View department information and employee statistics.

### 4. Attendance Management
- Record employee attendance.
- Manage check-in and check-out.
- Track attendance statuses.
- View attendance records and summaries.

### 5. Leave Management
- Submit leave requests.
- Review and manage leave applications.
- Approve or reject leave requests.
- Track leave records and statuses.

### 6. Salary Management
- Create and update employee salary records.
- Calculate net salary using allowances, bonuses, and deductions.
- Track pending and paid salaries.
- Mark salary payments as completed.
- Generate salary reports.
- Export salary reports as CSV.

### 7. Dashboard and Reports
- View workforce statistics.
- Monitor employee and department information.
- View attendance and leave summaries.
- Access salary reports and visualizations.

## Technologies Used

| Category | Technologies |
|---|---|
| Programming Language | Java 23 |
| Frontend | React, JavaScript, HTML, CSS |
| Backend | Spring Boot |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT, BCrypt |
| Build Tool | Maven |
| Testing | JUnit, Mockito, Spring Boot Test, Cypress |
| API Testing | Postman |
| Development Tools | VS Code, MySQL Workbench, XAMPP |

## Project Architecture

EmployeeHub follows a frontend-backend architecture.

```text
EmployeeHub/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   ├── cypress/
│   └── package.json
│
├── database-backups/
│
└── README.md
```

## Prerequisites

Install the following software before running the project:

- Java Development Kit (JDK) 23.
- Node.js and npm.
- MySQL Server or XAMPP.
- Git.
- Maven (or use the included Maven Wrapper).

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/SanjulaDilshan/EmployeeHub.git
cd EmployeeHub
```

### 2. Configure the Database

1. Start MySQL using XAMPP or your MySQL installation.
2. Create the database:

```sql
CREATE DATABASE employeehub_db;
```

3. Configure the database connection in the backend application properties.

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employeehub_db
spring.datasource.username=your_database_username
spring.datasource.password=your_database_password
```

Replace the example credentials with your own MySQL credentials.

### 3. Run the Backend

Navigate to the backend directory:

```powershell
cd backend
```

Run backend tests:

```powershell
.\mvnw.cmd clean test
```

Start the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

### 4. Run the Frontend

Open another terminal and navigate to the frontend directory:

```powershell
cd frontend
```

Install dependencies:

```powershell
npm install
```

Start the development server:

```powershell
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

## API Overview

The backend exposes RESTful APIs for the different system modules.

| Module | Base Endpoint |
|---|---|
| Authentication | `/api/auth` |
| Employees | `/api/employees` |
| Departments | `/api/departments` |
| Attendance | `/api/attendance` |
| Leave Management | `/api/leaves` |
| Salary Management | `/api/salaries` |

## Testing

EmployeeHub includes backend automated tests and frontend end-to-end tests.

### Backend Testing

Run:

```powershell
cd backend
.\mvnw.cmd clean test
```

Backend testing covers service-level and API integration functionality.

### Frontend Testing

Cypress is used for end-to-end testing.

Run all Cypress tests:

```powershell
cd frontend
npx cypress run
```

Run an individual test file:

```powershell
npx cypress run --spec "cypress/e2e/salary.cy.js"
```

## Database Backup and Recovery

EmployeeHub uses MySQL for persistent data storage.

### Create a Database Backup

```powershell
mysqldump -u your_username -p --single-transaction employeehub_db > employeehub_db_backup.sql
```

### Restore a Database Backup

```powershell
mysql -u your_username -p employeehub_db < employeehub_db_backup.sql
```

Always verify database backups by restoring them into a separate test database before relying on them for recovery.

## Future Improvements

- Cloud deployment.
- Enhanced reporting and analytics.
- Additional notification features.
- Improved security monitoring.
- Expanded automated test coverage.

## Author

**Sanjula Dilshan**

BSc in Computer Science – University of Jaffna

- GitHub: [SanjulaDilshan](https://github.com/SanjulaDilshan)
- LinkedIn: [Sanjula Dilshan](https://www.linkedin.com/in/sanjula-dilshan-jayarathna/)

---

*EmployeeHub – A centralized solution for employee and workforce management.*

## Screenshots

### Login
![Login](docs/screenshots/login.png)

### Dashboard
![Dashboard](docs/screenshots/Admin_dashboard.png)

### Employees
![Employees](docs/screenshots/Employee_dashboard.png)

### Departments
![Departments](docs/screenshots/Departments.png)

### Attendance
![Attendance](docs/screenshots/Attendance.png)

### Leave Management
![Leaves](docs/screenshots/Leaves.png)

### Salary Management
![Salaries](docs/screenshots/Salaries.png)