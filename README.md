# Student Management System — Enterprise Java Lab (Experiments 1–9)

A production-grade RESTful API built with **Spring Boot**, **Spring Data JPA**, **PostgreSQL**, **Bean Validation**, and **Spring Security**, implementing the Enterprise Java Lab curriculum (Experiments 1 through 9).

---

## 📋 Course Information
* **Course:** Enterprise Java Lab
* **Repository / Package Identifier:** `com.example.it30.studentmanagement`
* **Technology Stack:** Java 21, Spring Boot 4.1.0, Spring Data JPA (Hibernate), PostgreSQL, Spring Security, JUnit 5, MockMvc, Maven

---

## 🏛️ System Architecture

The application adopts the industry-standard **Layered Architecture**:

```
                       HTTP Request (JSON / Auth)
                                   │
                                   ▼
             ┌──────────────────────────────────────────┐
             │      Security Layer (SecurityConfig)     │
             │   (HTTP Basic Auth, CSRF, URL Filters)   │
             └─────────────────────┬────────────────────┘
                                   │
                                   ▼
             ┌──────────────────────────────────────────┐
             │    Web / Controller (HelloController)    │
             │   (@RestController, @Valid, Endpoints)   │
             └─────────────────────┬────────────────────┘
                                   │
                                   ▼
             ┌──────────────────────────────────────────┐
             │     Persistence Layer (Repositories)     │
             │    (StudentRepository, CourseRepository) │
             └─────────────────────┬────────────────────┘
                                   │
                                   ▼
             ┌──────────────────────────────────────────┐
             │      Relational Database (PostgreSQL)    │
             │       (students & course tables)         │
             └──────────────────────────────────────────┘
```

---

## 🧪 Detailed Lab Experiments & Implementations (Experiments 1–9)

### Experiment 1: Spring Boot Project Setup & Fundamentals
* **Objective:** Initialize a Spring Boot application using Maven, configure dependencies, and understand the project layout and `application.properties`.
* **Implementation:** Configured `pom.xml` with Spring Boot starters and configured `application.properties` with port `8081` and database credentials.

### Experiment 2: First REST Controller
* **Objective:** Build a simple `@RestController` with GET endpoints returning text and JSON responses.
* **Implementation:** Created `HelloController.java` exposing `/hello` returning `"Hello, Spring Boot!"` and `/student` returning a single `Student` JSON object serialized by Jackson.

### Experiment 3: Full CRUD Operations (In-Memory Prototype)
* **Objective:** Implement full Create, Read, Update, and Delete operations using HTTP methods (`GET`, `POST`, `PUT`, `DELETE`) with `@RequestBody` and `@PathVariable`.
* **Implementation:** Prototyped full CRUD logic initially with an in-memory `ArrayList<Student>`, understanding HTTP status codes (200 OK, 404 Not Found).

### Experiment 4: Database Persistence with Spring Data JPA
* **Objective:** Replace in-memory storage with relational database persistence using Spring Data JPA and Hibernate ORM.
* **Implementation:**
  * Configured `Student.java` as a JPA `@Entity` mapped to `@Table(name = "students")`.
  * Configured PostgreSQL datasource in `application.properties` with `spring.jpa.hibernate.ddl-auto=update`.
  * Created `StudentRepository` extending `JpaRepository<Student, Integer>`, gaining built-in methods (`save()`, `findAll()`, `findById()`, `deleteById()`).

### Experiment 5: Derived Queries, Pagination, and Sorting
* **Objective:** Query database records without writing SQL queries, implement pagination, and sort results.
* **Implementation:**
  * **Derived Query Methods:** Added `findByName(String name)`, `findByNameContaining(String keyword)`, and `findByEmail(String email)` in `StudentRepository`. Spring Data JPA derives the SQL query directly from method signatures.
  * **Pagination:** Added `Pageable` endpoint `GET /students/page?page=0&size=2`.
  * **Sorting:** Added `GET /students/sort/name` leveraging `Sort.by("name")`.

### Experiment 6: One-to-Many Relationship (Student ──> Course)
* **Objective:** Model and persist relational associations between entities using JPA annotations.
* **Implementation:**
  * One student can enroll in multiple courses.
  * **`Course.java`:** Modeled as `@Entity` with `@ManyToOne` `@JsonBackReference private Student student;` (the owning side storing foreign key `student_id`).
  * **`Student.java`:** Configured with `@OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)` and `@JsonManagedReference` to prevent circular JSON recursion.
  * Added `CourseRepository` and exposed `POST /students/{studentId}/courses` to associate courses to a student.

### Experiment 7: Input Validation & Centralized Exception Handling
* **Objective:** Validate incoming data and intercept validation exceptions globally to return user-friendly error responses.
* **Implementation:**
  * Added `spring-boot-starter-validation`.
  * Annotated `Student.java` fields with `@NotBlank` and `@Email`.
  * Enabled `@Valid` on `@RequestBody` parameters in `HelloController`.
  * Created `GlobalExceptionHandler` with `@RestControllerAdvice` and `@ExceptionHandler(MethodArgumentNotValidException.class)` returning HTTP 400 Bad Request with field-specific error messages.

### Experiment 8: REST API Testing using cURL & Automated Integration Tests
* **Objective:** Verify all endpoints and status codes (200, 400, 401, 404) using cURL and write automated tests using JUnit 5 and `MockMvc`.
* **Implementation:**
  * Updated `Student.java` ID generation to `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
  * Created automated integration tests in `StudentManagementApplicationTests.java` testing the `/hello` endpoint, validation failures, database creation, and security checks.

### Experiment 9: API Security with Spring Security
* **Objective:** Secure REST API endpoints using authentication and authorization.
* **Implementation:**
  * Added `spring-boot-starter-security`.
  * Configured credentials in `application.properties`:
    * Username: `admin`
    * Password: `admin123`
  * Created `SecurityConfig.java` to define `SecurityFilterChain`:
    * Public endpoint: `GET /hello` (permitted for all).
    * Protected endpoints: `/students/**`, `/courses/**` (require HTTP Basic authentication).
    * CSRF disabled for stateless REST API access.

---

## 🚀 How to Run the Project

### Prerequisites
1. **Java Development Kit (JDK 21 or higher)**
2. **Maven 3.9+** (or use included `./mvnw`)
3. **PostgreSQL** running on `localhost:5432` with database `studentdb` created:
   ```bash
   psql -U postgres -c "CREATE DATABASE studentdb;"
   ```

### Application Configuration
Review `src/main/resources/application.properties`:
```properties
spring.application.name=student-management
server.port=8081

# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/studentdb
spring.datasource.username=postgres
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Spring Security Credentials (Lab Demo)
spring.security.user.name=admin
spring.security.user.password=admin123
```

### Start the Application
Run the following command from the project root:
```bash
mvn spring-boot:run
```
The server will start at: `http://localhost:8081`

### Run Automated Tests (JUnit 5 + MockMvc)
```bash
mvn clean test
```

---

## 📡 API Reference & Verification (cURL Commands)

### 1. Public Endpoint (No Auth Required)
```bash
curl -i http://localhost:8081/hello
```
* **Status:** `200 OK`
* **Response:** `Hello, Spring Boot!`

---

### 2. Security Verification (Experiment 9)

#### A. Unauthorized Request (Missing Credentials):
```bash
curl -i http://localhost:8081/students
```
* **Status:** `401 Unauthorized`

#### B. Authorized Request (Valid Credentials):
```bash
curl -i -u admin:admin123 http://localhost:8081/students
```
* **Status:** `200 OK`

#### C. Invalid Credentials:
```bash
curl -i -u admin:wrongpassword http://localhost:8081/students
```
* **Status:** `401 Unauthorized`

---

### 3. Student CRUD Operations (Experiments 3, 4, 8)

#### A. Create Student (POST):
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Karan Verma","email":"karan@example.com"}'
```
* **Status:** `200 OK`
* **Response:** `{"id":8,"name":"Karan Verma","email":"karan@example.com","courses":[]}`

#### B. Read Student by ID (GET):
```bash
curl -i -u admin:admin123 http://localhost:8081/students/8
```
* **Status:** `200 OK`

#### C. Update Student (PUT):
```bash
curl -i -u admin:admin123 -X PUT http://localhost:8081/students/8 \
  -H "Content-Type: application/json" \
  -d '{"name":"Karan Sharma","email":"karan.sharma@example.com"}'
```
* **Status:** `200 OK`

#### D. Delete Student (DELETE):
```bash
curl -i -u admin:admin123 -X DELETE http://localhost:8081/students/8
```
* **Status:** `200 OK`
* **Response:** `Student deleted successfully`

#### E. Verify Deletion (404 Not Found):
```bash
curl -i -u admin:admin123 http://localhost:8081/students/8
```
* **Status:** `404 Not Found`

---

### 4. Search, Pagination & Sorting (Experiment 5)

* **Search by Exact Name:**
  ```bash
  curl -u admin:admin123 http://localhost:8081/students/search/name/Jami
  ```
* **Search by Partial Name (Keyword):**
  ```bash
  curl -u admin:admin123 http://localhost:8081/students/search/name/contains/Alice
  ```
* **Search by Email:**
  ```bash
  curl -u admin:admin123 http://localhost:8081/students/search/email/jami@example.com
  ```
* **Pagination (Page 0, 2 students per page):**
  ```bash
  curl -u admin:admin123 "http://localhost:8081/students/page?page=0&size=2"
  ```
* **Sorting (Alphabetical by Name):**
  ```bash
  curl -u admin:admin123 http://localhost:8081/students/sort/name
  ```

---

### 5. Relational Mapping: Student & Courses (Experiment 6)

#### Assign Course to Student #1:
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students/1/courses \
  -H "Content-Type: application/json" \
  -d '{"courseName":"Enterprise Java","credits":4}'
```

#### View Student with Nested Courses:
```bash
curl -u admin:admin123 http://localhost:8081/students/1
```
* **Response:**
  ```json
  {
    "id": 1,
    "name": "Jami",
    "email": "jami@example.com",
    "courses": [
      {
        "id": 1,
        "courseName": "Enterprise Java",
        "credits": 4
      }
    ]
  }
  ```

---

### 6. Bean Validation & Exception Handling (Experiment 7)

#### Trigger Validation Error (HTTP 400 Bad Request):
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students \
  -H "Content-Type: application/json" \
  -d '{"name":"","email":"invalid-email"}'
```
* **Status:** `400 Bad Request`
* **Response:**
  ```json
  {
    "name": "Student name is required",
    "email": "Please provide a valid email address"
  }
  ```

---

## 🎯 Key Learning Outcomes
1. **Separation of Concerns:** Layered architecture clearly dividing HTTP handling (Controller), business rules (Entity/Validation), persistence (Repository), and security (SecurityConfig).
2. **Object-Relational Mapping (ORM):** Managing database tables, relationships (`@OneToMany`, `@ManyToOne`), and foreign keys through Java objects rather than manual SQL queries.
3. **Data Integrity & Validation:** Enforcing constraints at the presentation boundary using standard Bean Validation (`@Valid`, `@NotBlank`, `@Email`) and returning readable error envelopes using `@RestControllerAdvice`.
4. **Security Principles:** Implementing authentication barriers to protect sensitive business endpoints while keeping landing or health endpoints publicly accessible.
5. **Quality Assurance:** Building automated regression test suites with JUnit and MockMvc to safeguard API contracts across refactoring.
