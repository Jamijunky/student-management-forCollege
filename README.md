# Student Management System - Enterprise Java Lab (Experiments 1–9)

* **Course:** Enterprise Java Lab
* **Package:** `com.example.it30.studentmanagement`
* **Technologies:** Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Hibernate, Spring Security, JUnit 5, MockMvc

---

## Project Overview

This repository contains the complete implementation of the Enterprise Java Lab experiments (1 through 9). The project is built using Spring Boot with a layered architecture (Controller, Service/Entity, Repository) connected to a PostgreSQL database.

It demonstrates building REST APIs, CRUD operations, database persistence, derived query methods, pagination and sorting, relational entity mappings (One-to-Many), input validation with global exception handling, automated integration testing, and basic security using Spring Security.

---

## Lab Experiments Covered

### Experiment 1 & 2: Project Setup & Basic REST Controller
* Initialized Spring Boot project using Maven with `spring-boot-starter-webmvc`.
* Configured `application.properties` (port `8081`).
* Created `HelloController.java` with basic GET endpoints:
  * `GET /hello` - returns a simple string response.
  * `GET /student` - returns a sample Student JSON object.

### Experiment 3: In-Memory CRUD Operations
* Implemented full CRUD functionality using an in-memory `ArrayList<Student>` in the controller.
* Handled HTTP methods:
  * `GET /students` - retrieve all students.
  * `POST /students` - add a student.
  * `GET /students/{id}` - get student by ID (returns 404 if not found).
  * `PUT /students/{id}` - update student details.
  * `DELETE /students/{id}` - delete student from list.

### Experiment 4: Database Persistence using Spring Data JPA & PostgreSQL
* Added `spring-boot-starter-data-jpa` and `postgresql` dependencies.
* Configured PostgreSQL connection in `application.properties`:
  * URL: `jdbc:postgresql://localhost:5432/studentdb`
  * Hibernate setting: `spring.jpa.hibernate.ddl-auto=update`
* Converted `Student.java` into a JPA `@Entity` mapped to table `students`.
* Created `StudentRepository` interface extending `JpaRepository<Student, Integer>`.
* Updated `HelloController` to inject `StudentRepository` and persist records directly in PostgreSQL.

### Experiment 5: Derived Queries, Pagination, and Sorting
* Extended `StudentRepository` with custom derived query methods:
  * `findByName(String name)`
  * `findByNameContaining(String keyword)`
  * `findByEmail(String email)`
* Added pagination support using Spring Data's `Pageable`:
  * `GET /students/page?page=0&size=2`
* Added sorting endpoint using `Sort`:
  * `GET /students/sort/name`

### Experiment 6: One-to-Many Relationship (Student -> Courses)
* Modeled relationship: One Student can have multiple Courses.
* Created `Course.java` entity with fields (`id`, `courseName`, `credits`) and `@ManyToOne` reference to `Student`.
* Added `@OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)` in `Student.java`.
* Used Jackson annotations `@JsonManagedReference` and `@JsonBackReference` to avoid circular JSON serialization issues.
* Created `CourseRepository` and endpoint `POST /students/{studentId}/courses` to assign courses to a specific student.

### Experiment 7: Input Validation & Centralized Exception Handling
* Added `spring-boot-starter-validation` dependency.
* Added validation annotations to `Student.java`:
  * `@NotBlank(message = "Student name is required")`
  * `@NotBlank(message = "Student email is required")`
  * `@Email(message = "Please provide a valid email address")`
* Added `@Valid` in `HelloController` for POST and PUT requests.
* Created `GlobalExceptionHandler` annotated with `@RestControllerAdvice` to intercept `MethodArgumentNotValidException` and return formatted JSON error messages with HTTP 400 Bad Request.

### Experiment 8: Automated API Testing (JUnit 5 & MockMvc)
* Configured auto-increment primary keys using `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
* Created integration tests in `StudentManagementApplicationTests.java` using `@SpringBootTest` and `@AutoConfigureMockMvc`.
* Automated tests verify:
  * Context loading and application startup.
  * Public `/hello` endpoint returning 200 OK.
  * Unauthenticated requests to protected endpoints returning 401 Unauthorized.
  * Authenticated requests returning 200 OK.
  * Invalid student payloads properly triggering validation (400 Bad Request with field error messages).
  * Valid student creation returning 200 OK with generated ID.

### Experiment 9: API Security with Spring Security
* Added `spring-boot-starter-security`.
* Configured basic authentication credentials in `application.properties`:
  * `spring.security.user.name=admin`
  * `spring.security.user.password=admin123`
* Created `SecurityConfig.java` to define the security filter chain:
  * Public endpoint: `GET /hello` is accessible without authentication.
  * Protected endpoints: all other routes (`/students/**`, `/courses/**`) require HTTP Basic authentication.
  * CSRF disabled for stateless REST client testing.

---

## How to Run the Application

### 1. Database Setup
Make sure PostgreSQL is running on `localhost:5432` and create the database:
```sql
CREATE DATABASE studentdb;
```

### 2. Configure Database Credentials
Check `src/main/resources/application.properties` and verify your username and password:
```properties
spring.application.name=student-management
server.port=8081

spring.datasource.url=jdbc:postgresql://localhost:5432/studentdb
spring.datasource.username=postgres
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.security.user.name=admin
spring.security.user.password=admin123
```

### 3. Build and Run
Using Maven:
```bash
mvn spring-boot:run
```
The server will run on: `http://localhost:8081`

### 4. Running Automated Tests
```bash
mvn clean test
```

---

## Testing Endpoints with cURL

### Public Endpoint
```bash
curl -i http://localhost:8081/hello
```

### Authentication Testing
Unauthenticated request (returns 401 Unauthorized):
```bash
curl -i http://localhost:8081/students
```

Authenticated request with valid credentials (returns 200 OK):
```bash
curl -i -u admin:admin123 http://localhost:8081/students
```

### CRUD Operations
Create a new student:
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Karan Verma","email":"karan@example.com"}'
```

Get student by ID:
```bash
curl -i -u admin:admin123 http://localhost:8081/students/1
```

Update student:
```bash
curl -i -u admin:admin123 -X PUT http://localhost:8081/students/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Karan Sharma","email":"karan.sharma@example.com"}'
```

Delete student:
```bash
curl -i -u admin:admin123 -X DELETE http://localhost:8081/students/1
```

### Search, Sort, and Pagination
Search by name:
```bash
curl -u admin:admin123 http://localhost:8081/students/search/name/Jami
```

Search by keyword:
```bash
curl -u admin:admin123 http://localhost:8081/students/search/name/contains/Alice
```

Sorted by name:
```bash
curl -u admin:admin123 http://localhost:8081/students/sort/name
```

Pagination:
```bash
curl -u admin:admin123 "http://localhost:8081/students/page?page=0&size=2"
```

### Course Relationship
Add a course to a student:
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students/1/courses \
  -H "Content-Type: application/json" \
  -d '{"courseName":"Enterprise Java","credits":4}'
```

Get all courses:
```bash
curl -u admin:admin123 http://localhost:8081/courses
```

### Input Validation
Test invalid student (returns 400 Bad Request with field errors):
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students \
  -H "Content-Type: application/json" \
  -d '{"name":"","email":"invalid-email"}'
```

---

## Learning Outcomes
* Built a complete REST API using Spring Boot adhering to the Controller-Repository pattern.
* Learned ORM mapping and handling relationships (`@OneToMany`, `@ManyToOne`) without circular recursion.
* Understood query derivation in Spring Data JPA alongside pagination and sorting.
* Handled validation errors centrally using `@RestControllerAdvice` and standard Bean Validation annotations.
* Wrote integration tests with `MockMvc` to verify endpoint status codes and JSON response bodies.
* Implemented basic authentication to secure API endpoints with Spring Security.
