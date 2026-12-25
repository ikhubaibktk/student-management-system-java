# Student Management System — Java

![Java](https://img.shields.io/badge/Java-Console%20App-11191B?style=flat-square&logo=openjdk&logoColor=00D9A0)
![Storage](https://img.shields.io/badge/Storage-CSV%20Files-11191B?style=flat-square&logoColor=00D9A0)

A console-based Student Management System built for the Programming Fundamentals course at COMSATS University Islamabad — admin and student roles, file-based storage, enrolments, marks, grades and report cards.

**Highlights**

- **Admin:** add / update / delete students and courses, enrol students, enter marks with automatic grading (A–F), view students by department, semester or course, generate report cards, see top performers per course
- **Student:** login, view profile, enrolled courses and grades
- Data persists in plain-text CSV files under `data/` — no database setup needed
- Sample data included so it runs immediately

## Run it

Requires JDK 8 or newer.

```bash
javac -d out src/StudentManagementSystem.java
java -cp out StudentManagementSystem
```

Run from the project root so the `data/` folder is found (it is created automatically if missing).

**Demo logins**

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `12345` |
| Student | `ali` | `ali123` |
| Student | `sara` | `sara123` |

> Demo credentials only — change them before any real use. Passwords are stored in plain text in this learning project; a production system would hash them (see my [SecureVault](https://github.com/ikhubaibktk/securevault-microfinance) project for scrypt + TOTP done properly).

## How it works

| File | Contents |
|---|---|
| `src/StudentManagementSystem.java` | Entire application: menus, auth, CRUD, enrolment, grading, reports |
| `data/students.txt` | `name,regNo,department,semester,username,password` |
| `data/courses.txt` | `courseName,courseCode,creditHours` |
| `data/enrollments.txt` | `username,courseCode` |
| `data/results.txt` | `regNo,courseName,marks,grade` |

Grading: A ≥ 85, B ≥ 70, C ≥ 55, D ≥ 40, F below 40. Report cards are saved to `data/ReportCard_<regNo>.txt`.

## Improvements over the original submission

- Replaced hard-coded Windows paths (`D:\...`) with portable relative `data/` paths — runs anywhere
- Data files auto-created on first run; sample data included
- Input validation (non-numeric menu input, marks range 0–100)
- Cleaner structure: shared CSV read/write helpers instead of repeated file code

## Author

**Muhammad Khubaib** — Software Engineering student, COMSATS University Islamabad.
[GitHub](https://github.com/ikhubaibktk) · [LinkedIn](https://www.linkedin.com/in/ikhubaibktk/)
