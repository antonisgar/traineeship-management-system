# Traineeship Management System

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-brightgreen?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6-6DB33F?logo=springsecurity)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Server--Side%20UI-005F0F?logo=thymeleaf)
![Tests](https://img.shields.io/badge/Tests-JUnit%205%20%26%20Mockito-25A162)

A full-stack web application built with **Spring Boot**, **Spring Security**, **Spring Data JPA**, **Thymeleaf**, and **MySQL** to streamline the end-to-end lifecycle of university student traineeships — from position announcements and student applications to strategy-driven matching, supervisor assignment, progress logbooks, evaluations, notifications, and final grading.

---

## Table of Contents

- [Overview](#overview)
- [Features by Role](#features-by-role)
- [Architecture & Design Patterns](#architecture--design-patterns)
- [Domain Model](#domain-model)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Running Tests](#running-tests)
- [Authors](#authors)

---

## Overview

Managing university traineeships involves coordinating four distinct stakeholder groups: **Students**, **Companies**, **Professors**, and the **Traineeship Committee**. This platform centralizes the entire workflow in a single role-based web application:

1. **Companies** publish traineeship positions with required skills, topics, and dates.
2. **Students** maintain their academic profile, interests, preferred location, and flag themselves as looking for a traineeship.
3. The **Committee** matches students to open positions and assigns academic supervisors using interchangeable matching strategies (**Strategy & Factory Patterns**).
4. During the traineeship, **Students** record progress in a digital logbook, while **Companies** and **Professors** submit structured evaluations.
5. The **Committee** monitors evaluations and finalizes each traineeship with a **Pass / Fail** grade, automatically sending in-app notifications to all involved parties at every milestone.

---

## Features by Role

### Student
- Manage profile (full name, university ID / AM, GPA, skills, interests, preferred location, and traineeship application status).
- View assigned traineeship details (company, supervisor, schedule, and status).
- Submit and view dated progress entries in the **Traineeship Logbook**.
- Receive in-app notifications for position assignments, supervisor assignments, evaluations, and final completion.

### Company
- Manage company profile (name and location).
- Announce new traineeship positions (title, description, date range, required skills, and topics of interest).
- View and delete open offered positions; track assigned positions.
- Evaluate assigned students on **motivation**, **effectiveness**, and **efficiency** (1–5 scale).
- Receive notifications when positions are assigned, evaluated, or completed.

### Professor (Academic Supervisor)
- Manage profile and academic areas of interest.
- View all currently supervised traineeship positions.
- Evaluate supervised **students** (motivation, effectiveness, efficiency) and host **companies** (facilities and guidance) on a 1–5 scale.
- Receive notifications for new supervision assignments and traineeship completions.

### Traineeship Committee
- Review all student applicants looking for a traineeship.
- Match students to open positions using selectable **Position Search Strategies**:
  - Match by **Interests**
  - Match by **Preferred Location**
  - Match by **Interests & Location**
  - **No filter** (browse all open positions)
- Assign academic supervisors to in-progress traineeships using selectable **Supervisor Assignment Strategies**:
  - Match by **Interests**
  - Match by **Interests & Load** (only unassigned/available professors)
  - **No filter** (browse all professors)
- Monitor running positions, inspect student & company evaluations, finalize traineeships with a **Pass / Fail** grade, and archive completed positions.

---

## Architecture & Design Patterns

The application follows a **Layered MVC Architecture** with clear separation of concerns:

```mermaid
flowchart TD
    Views["Thymeleaf HTML Views"] --> Controllers["Controllers (Spring MVC)"]
    Controllers --> Services["Services (Business Logic)"]
    Controllers --> Domain["Domain Entities (JPA)"]
    Services --> Mappers["Mappers (Spring Data JPA Repositories)"]
    Services --> Strategies["Strategies (Strategy + Factory Patterns)"]
    Services --> Domain
    Config["Config (Spring Security + WebMVC)"] --> Controllers
    Mappers --> DB[("MySQL Database")]
    Mappers --> Domain
```

### Key Engineering Highlights
- **Strategy & Factory Design Patterns (`strategies` package):** Both position matching (`PositionsSearchStrategy` + `PositionsSearchFactory`) and supervisor assignment (`SupervisorAssignmentStrategy` + `SupervisorAssignmentFactory`) are decoupled behind interfaces, making it easy to add new matching heuristics without modifying committee service code.
- **Role-Based Authentication & Authorization (`config` package):** Configured with Spring Security 6, `BCryptPasswordEncoder` for password hashing, a custom `UserDetailsServiceImpl` unifying all four user roles, and `CustomSecuritySuccessHandler` to redirect users to their role-specific dashboard upon login.
- **Event-Driven In-App Notifications (`NotificationsService`):** Automatically notifies relevant stakeholders (students, companies, professors) when positions or supervisors are assigned, evaluations are submitted, or traineeships conclude.

---

## Domain Model

Core JPA entities persisted in MySQL:
- `User` (base class) → extended by `Student`, `Company`, `Professor`, and `Committee` with `Role` enum (`STUDENT`, `COMPANY`, `PROFESSOR`, `COMMITTEE`).
- `TraineeshipPosition` — central entity linking a `Company`, `Student`, and `Professor`, tracking assignment/completion status and pass/fail grade.
- `LogbookReport` — dated progress entries linked to a `TraineeshipPosition`.
- `StudentEvaluation` & `CompanyEvaluation` — structured 1–5 ratings linked to a `TraineeshipPosition`.
- `Notification` — timestamped messages between `User` sender and receiver.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.4.3 (Web, Data JPA, Security) |
| **Frontend** | Thymeleaf, HTML5, CSS, Spring Security Thymeleaf Extras |
| **Database** | MySQL (Hibernate ORM) |
| **Build Tool** | Maven (with Maven Wrapper `mvnw`) |
| **Testing** | JUnit 5, Mockito, Spring Boot Test (`@WebMvcTest`, `MockMvc`) |

---

## Project Structure

```text
src/
├── main/
│   ├── java/myy803/traineeshipmanagement/
│   │   ├── config/          # Spring Security, BCrypt, role-based login success handler, WebMVC config
│   │   ├── controllers/     # Authentication, Student, Company, Professor, Committee controllers
│   │   ├── domain/          # JPA entities (User hierarchy, TraineeshipPosition, Evaluations, Logbook, Notification)
│   │   ├── mappers/         # Spring Data JPA repositories
│   │   ├── services/        # Business logic interfaces & implementations + Notifications & UserDetailsService
│   │   └── strategies/      # Strategy & Factory implementations for position search & supervisor assignment
│   └── resources/
│       ├── templates/       # Thymeleaf views grouped by role (authentication, student, company, professor, committee)
│       ├── static/          # Static assets (images, etc.)
│       └── application.properties
└── test/
    └── java/
        ├── controllerstests/ # MockMvc controller slice tests (5 test suites)
        └── servicestests/    # Mockito unit tests for service layer (5 test suites)
```

---

## Getting Started

### Prerequisites
- **Java 17+**
- **MySQL 8+**
- **Maven** (optional — the included `./mvnw` / `mvnw.cmd` wrapper works out of the box)

### 1. Clone the repository
```bash
git clone https://github.com/<your-username>/traineeshipmanagement.git
cd traineeshipmanagement
```

### 2. Create the MySQL database
```sql
CREATE DATABASE traineeshipmanagementdb;
```

### 3. Configure database credentials
Update `src/main/resources/application.properties` with your local MySQL credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/traineeshipmanagementdb?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 4. Run the application
Hibernate (`spring.jpa.hibernate.ddl.auto=update`) will automatically generate the required tables on startup.

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```

Then open your browser at **http://localhost:8080**.

> **Optional Seed Data:** After the tables are created on first startup, you can import `myy803_tables.sql` into `traineeshipmanagementdb` to populate sample students, companies, professors, and traineeship positions.

---

## Running Tests

The project includes **10 test suites** covering both the **service layer** (unit tests with Mockito) and the **controller layer** (web slice tests with `@WebMvcTest` and `MockMvc`), testing both happy-path and edge/error scenarios.

```bash
# Linux / macOS
./mvnw test

# Windows
.\mvnw.cmd test
```

---

## Authors

- **Antonios Garnelis**
- **Panagiotis Ntovonis**

Developed as a team Agile/Scrum project for the *Software Engineering (MYY803)* course.
