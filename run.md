# Student Management API – Experiments 1 to 7

## Experiment 1: Basic REST Endpoint
Paste this into your browser:
👉 http://localhost:8081/hello

Shows:
```
Hello, Spring Boot!
```

---

## Experiment 2: Single Student JSON Object
Paste this into your browser:
👉 http://localhost:8081/student

Shows:
```json
{
  "id": 1,
  "name": "Rahul",
  "email": "rahul@example.com"
}
```

---

## Experiment 3: Get All Students & By ID (CRUD Read)
Paste these into your browser:

👉 http://localhost:8081/students
Shows: List of all students in the database (Jami, Alice Smith, Bob Johnson, etc.)

👉 http://localhost:8081/students/1
Shows: Student with ID 1 (Jami)

---

## Experiment 4: Custom Search Queries
Paste these into your browser:

* Search by exact name:
  👉 http://localhost:8081/students/search/name/Jami
  *(Or full name: http://localhost:8081/students/search/name/Alice%20Smith)*

* Search by keyword (partial / contains name):
  👉 http://localhost:8081/students/search/name/contains/Alice
  *(Or: http://localhost:8081/students/search/name/contains/Smith)*

* Search by email:
  👉 http://localhost:8081/students/search/email/jami@example.com

---

## Experiment 5: Sorting & Pagination
Paste these into your browser:

* Sorted by name (A to Z):
  👉 http://localhost:8081/students/sort/name
  *(Shows sorted: Alice Smith → Bob Johnson → Catherine Zhang → David Miller → Emma Watson → Jami)*

* Pagination (Page 0, 2 students per page):
  👉 http://localhost:8081/students/page?page=0&size=2

* Pagination (Page 1, next 2 students):
  👉 http://localhost:8081/students/page?page=1&size=2

---

## Experiment 6: Courses & One-to-Many Relationship

### 1. Add courses to Student 1 (run in VS Code terminal once):
```bash
curl -X POST http://localhost:8081/students/1/courses -H "Content-Type: application/json" -d '{"courseName":"Enterprise Java","credits":4}'
curl -X POST http://localhost:8081/students/1/courses -H "Content-Type: application/json" -d '{"courseName":"Database Management Systems","credits":3}'
```

### 2. View in browser:
* View All Courses:
  👉 http://localhost:8081/courses

* View Student with their assigned Courses:
  👉 http://localhost:8081/students/1
  *(Shows student with their nested "courses": [...] array, without infinite JSON recursion)*

---

## Experiment 7: Adding input validation and centralized exception handling (@Valid, @ExceptionHandler) to the API.

Run these in your VS Code terminal:

### 1. Show Validation Failure (HTTP 400 Bad Request):
```bash
curl -i -X POST http://localhost:8081/students -H "Content-Type: application/json" -d '{"id":10,"name":"","email":"not-an-email"}'
```

Output we will see:
```http
HTTP/1.1 400 Bad Request
{
  "name": "Student name is required",
  "email": "Please provide a valid email address"
}
```

### 2. Show Successful Valid Student Creation:
```bash
curl -i -X POST http://localhost:8081/students -H "Content-Type: application/json" -d '{"id":10,"name":"Neha Sharma","email":"neha@example.com"}'
```

Output we will see:
```http
HTTP/1.1 200 OK
{
  "id": 10,
  "name": "Neha Sharma",
  "email": "neha@example.com",
  "courses": []
}
```

### 3. Verify in browser:
👉 http://localhost:8081/students/10
*(Shows the newly created valid student Neha Sharma)*