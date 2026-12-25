# Student Management System — Java

![Java](https://img.shields.io/badge/Java-Console%20App-11191B?style=flat-square&logo=openjdk&logoColor=00D9A0)
![Storage](https://img.shields.io/badge/Storage-CSV%20Files-11191B?style=flat-square&logoColor=00D9A0)

A console-based Student Management System built for the Programming Fundamentals course at COMSATS University Islamabad — admin and student roles, file-based storage, enrolments, marks, grades and report cards.

**Highlights**

- **Admin:** add / update / delete students and courses, enrol students, enter marks with automatic grading (A–F), view students by department, semester or course, generate report cards, see top performers per course
- **Student:** login, view profile, enrolled courses, grades and GPA, and change password
- Data persists in plain-text CSV files under `sms_data/` — no database setup needed
- Sample data included so it runs immediately

## Run it

Requires JDK 8 or newer.

```bash
javac -d out src/StudentManagementSystem.java
java -cp out StudentManagementSystem
```

Run from the project root so the `sms_data/` folder is found (it is created automatically if missing).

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
| `sms_data/students.txt` | `name,regNo,department,semester,username,password` |
| `sms_data/courses.txt` | `courseName,courseCode,creditHours` |
| `sms_data/enrollments.txt` | `regNo,courseCode` |
| `sms_data/results.txt` | `regNo,courseCode,marks` (grade computed) |

Grading: A ≥ 85, B ≥ 70, C ≥ 55, D ≥ 40, F below 40. Report cards are saved to `sms_data/ReportCard_<regNo>.txt`.

## Improvements over the original submission

- Portable relative `sms_data/` paths — runs anywhere (original used hard-coded Windows paths)
- GPA weighted by credit hours, change-password, list-courses and atomic file updates
- Sample data included; input validation throughout

## Author

**Muhammad Khubaib** — Software Engineering student, COMSATS University Islamabad.
[GitHub](https://github.com/ikhubaibktk) · [LinkedIn](https://www.linkedin.com/in/ikhubaibktk/)
