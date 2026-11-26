# Student Management System

Enterprise Java Lab Submission (Experiments 1 to 9)  
**Package:** `com.example.it30.studentmanagement`  
**Stack:** Java 21, Spring Boot, Spring Data JPA, PostgreSQL, Spring Security, JUnit 5

---

## About the Project

This is my lab submission for Enterprise Java covering Experiments 1 through 9. The project is a REST API built using Spring Boot that handles student records and course enrollments. 

It starts from basic controller setup and in-memory CRUD operations, moves to PostgreSQL database persistence using Spring Data JPA, implements search/sorting/pagination, sets up a One-to-Many relationship between students and courses, adds request validation with exception handling, and wraps up with automated tests and Spring Security.

---

## What was done in each experiment

### Experiment 1 & 2: Project Setup and Basic Controller
* Created a basic Spring Boot Maven project with web dependencies.
* Changed server port to 8081 in `application.properties`.
* Built `HelloController.java` to test basic GET routes:
  * `/hello` -> returns a simple string.
  * `/student` -> returns dummy student details as JSON.

### Experiment 3: In-Memory CRUD
* Built full CRUD routes inside `HelloController` using a local `ArrayList<Student>` before connecting any database.
* Added routes for getting all students (`GET /students`), adding a student (`POST /students`), getting one by ID (`GET /students/{id}`), updating (`PUT /students/{id}`), and deleting (`DELETE /students/{id}`).

### Experiment 4: Connecting to PostgreSQL with Spring Data JPA
* Switched from in-memory list to PostgreSQL database (`studentdb`).
* Added `spring-boot-starter-data-jpa` and `postgresql` dependencies in `pom.xml`.
* Made `Student.java` an `@Entity` with `@Table(name = "students")`.
* Created `StudentRepository` extending `JpaRepository<Student, Integer>` to let Spring handle SQL operations (`findAll`, `save`, `findById`, `deleteById`).

### Experiment 5: Custom Search Queries, Pagination & Sorting
* Added derived query methods in `StudentRepository` so we don't have to write raw SQL:
  * `findByName(String name)`
  * `findByNameContaining(String keyword)`
  * `findByEmail(String email)`
* Added pagination using `Pageable` (`GET /students/page?page=0&size=2`).
* Added alphabetical sorting by name (`GET /students/sort/name`).

### Experiment 6: Student to Course Relationship (One-to-Many)
* Created a `Course` entity with fields: `id`, `courseName`, `credits`.
* Linked it so one student can have multiple courses:
  * Added `@OneToMany` in `Student.java`.
  * Added `@ManyToOne` in `Course.java` (owning side storing `student_id`).
* Used `@JsonManagedReference` and `@JsonBackReference` to prevent infinite looping when returning JSON.
* Created `CourseRepository` and an endpoint `POST /students/{studentId}/courses` to assign a course to a student.

### Experiment 7: Input Validation & Error Handling
* Added `spring-boot-starter-validation`.
* Added validation checks in `Student.java`:
  * `@NotBlank` for name and email.
  * `@Email` to make sure email format is correct.
* Added `@Valid` in the controller for POST and PUT.
* Created `GlobalExceptionHandler.java` using `@RestControllerAdvice` to catch validation errors and send back clean 400 Bad Request responses showing which fields failed.

### Experiment 8: Automated Integration Testing
* Changed the ID generation in `Student.java` to `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
* Wrote automated tests in `StudentManagementApplicationTests.java` using JUnit 5 and `MockMvc`.
* Tests check that:
  * The application context loads properly.
  * The public `/hello` route returns 200 OK.
  * Protected routes return 401 Unauthorized when no credentials are provided.
  * Authenticated requests return 200 OK.
  * Invalid data triggers 400 Bad Request with field error messages.
  * Valid student creation saves correctly.

### Experiment 9: Securing the API with Spring Security
* Added `spring-boot-starter-security`.
* Set demo credentials in `application.properties`:
  * username: `admin`
  * password: `admin123`
* Created `SecurityConfig.java`:
  * Kept `/hello` public so anyone can access it.
  * Locked down all student and course endpoints so they require HTTP Basic authentication.
  * Disabled CSRF since we are testing stateless REST APIs.

---

## How to Run

### 1. Setup Database
Make sure PostgreSQL is running locally and create the database in terminal/DBeaver:
```sql
CREATE DATABASE studentdb;
```

### 2. Check Database Settings
The settings in `src/main/resources/application.properties` are:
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
*(Update username or password if your local postgres setup is different)*

### 3. Start the Server
Run using Maven:
```bash
mvn spring-boot:run
```
App starts at: `http://localhost:8081`

### 4. Run Tests
```bash
mvn clean test
```

---

## Testing the APIs with cURL

### 1. Public Route
```bash
curl -i http://localhost:8081/hello
```
Should return 200 OK and `Hello, Spring Boot!`.

### 2. Testing Security
Without username/password (returns 401):
```bash
curl -i http://localhost:8081/students
```

With correct credentials (returns 200 OK):
```bash
curl -i -u admin:admin123 http://localhost:8081/students
```

### 3. Adding and Managing Students
Add a student:
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Karan Verma","email":"karan@example.com"}'
```

Get student by ID:
```bash
curl -i -u admin:admin123 http://localhost:8081/students/1
```

Update student details:
```bash
curl -i -u admin:admin123 -X PUT http://localhost:8081/students/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Karan Sharma","email":"karan.sharma@example.com"}'
```

Delete student:
```bash
curl -i -u admin:admin123 -X DELETE http://localhost:8081/students/1
```

### 4. Search, Sort, and Paging
Search by name:
```bash
curl -u admin:admin123 http://localhost:8081/students/search/name/Jami
```

Search by keyword in name:
```bash
curl -u admin:admin123 http://localhost:8081/students/search/name/contains/Ali
```

Sort students alphabetically:
```bash
curl -u admin:admin123 http://localhost:8081/students/sort/name
```

Get page 0 (2 students per page):
```bash
curl -u admin:admin123 "http://localhost:8081/students/page?page=0&size=2"
```

### 5. Adding Courses
Assign course to student 1:
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students/1/courses \
  -H "Content-Type: application/json" \
  -d '{"courseName":"Enterprise Java","credits":4}'
```

Get all courses:
```bash
curl -u admin:admin123 http://localhost:8081/courses
```

### 6. Testing Validation
Send empty name or bad email to see the 400 error response:
```bash
curl -i -u admin:admin123 -X POST http://localhost:8081/students \
  -H "Content-Type: application/json" \
  -d '{"name":"","email":"bad-email"}'
```

---

## Key Learnings
* How Spring Boot uses controllers and repositories to organize backend code.
* Connecting a database with JPA/Hibernate instead of writing boilerplate JDBC code.
* Mapping relationships between tables (`@OneToMany` / `@ManyToOne`) and avoiding JSON recursion.
* Validating user input using annotations and catching errors with `@RestControllerAdvice`.
* Writing automated tests with `MockMvc` to verify APIs.
* Protecting endpoints with basic authentication using Spring Security.
