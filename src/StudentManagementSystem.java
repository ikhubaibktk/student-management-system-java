import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Student Management System — Programming Fundamentals terminal project.
 *
 * Console application with two roles:
 *   Admin   — manage students, courses, enrolments, marks, reports.
 *   Student — view profile, enrolled courses and grades.
 *
 * Data is stored in plain-text CSV files under data/ (created automatically).
 * Demo admin login: admin / 12345  (change before any real use).
 */
public class StudentManagementSystem {

    private static final Path DATA_DIR = Paths.get("data");
    private static final Path STUDENTS = DATA_DIR.resolve("students.txt");
    private static final Path COURSES = DATA_DIR.resolve("courses.txt");
    private static final Path ENROLLMENTS = DATA_DIR.resolve("enrollments.txt");
    private static final Path RESULTS = DATA_DIR.resolve("results.txt");

    public static void main(String[] args) throws IOException {
        Files.createDirectories(DATA_DIR);
        for (Path f : Arrays.asList(STUDENTS, COURSES, ENROLLMENTS, RESULTS)) {
            if (!Files.exists(f)) Files.createFile(f);
        }
        Scanner sc = new Scanner(System.in);
        System.out.println("Welcome to the Student Management System");
        while (true) {
            System.out.println("\nPlease select user type:");
            System.out.println("1. Admin\n2. Student\n3. Exit");
            System.out.print("Enter your choice: ");
            int choice = readInt(sc);
            switch (choice) {
                case 1:
                    if (verifyAdmin(sc)) adminMenu(sc);
                    else System.out.println("Admin login failed.");
                    break;
                case 2:
                    String user = verifyStudent(sc);
                    if (user != null) studentMenu(sc, user);
                    else System.out.println("Student login failed.");
                    break;
                case 3:
                    System.out.println("Exiting the system. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice, please try again.");
            }
        }
    }

    // ---------- helpers ----------
    private static int readInt(Scanner sc) {
        while (!sc.hasNextInt()) { sc.next(); System.out.print("Enter a number: "); }
        return sc.nextInt();
    }

    private static List<String[]> readCsv(Path file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            if (!line.trim().isEmpty()) rows.add(line.split(",", -1));
        }
        return rows;
    }

    private static void writeCsv(Path file, List<String[]> rows) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String[] r : rows) lines.add(String.join(",", r));
        Files.write(file, lines);
    }

    private static void appendCsv(Path file, String... fields) throws IOException {
        Files.write(file, Collections.singletonList(String.join(",", fields)),
                StandardOpenOption.APPEND);
    }

    private static String grade(int marks) {
        if (marks >= 85) return "A";
        if (marks >= 70) return "B";
        if (marks >= 55) return "C";
        if (marks >= 40) return "D";
        return "F";
    }

    // ---------- authentication ----------
    private static boolean verifyAdmin(Scanner sc) {
        System.out.print("Enter admin username: ");
        String username = sc.next();
        System.out.print("Enter admin password: ");
        String password = sc.next();
        boolean ok = username.equals("admin") && password.equals("12345");
        System.out.println(ok ? "Admin login successful." : "Invalid credentials.");
        return ok;
    }

    private static String verifyStudent(Scanner sc) throws IOException {
        System.out.print("Enter student username: ");
        String username = sc.next();
        System.out.print("Enter student password: ");
        String password = sc.next();
        for (String[] p : readCsv(STUDENTS)) {
            if (p.length >= 6 && p[4].equals(username) && p[5].equals(password)) {
                System.out.println("Student login successful.");
                return username;
            }
        }
        System.out.println("Invalid credentials.");
        return null;
    }

    // ---------- menus ----------
    private static void adminMenu(Scanner sc) throws IOException {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add new student\n2. Update student record\n3. Delete student record");
            System.out.println("4. Add new course\n5. Update course\n6. Delete course");
            System.out.println("7. Enrol student in course\n8. Enter marks & compute results");
            System.out.println("9. View students by department/semester/course");
            System.out.println("10. Generate & save report card\n11. Top performers per course\n12. Logout");
            System.out.print("Enter your choice: ");
            switch (readInt(sc)) {
                case 1: addStudent(sc); break;
                case 2: updateStudent(sc); break;
                case 3: deleteStudent(sc); break;
                case 4: addCourse(sc); break;
                case 5: updateCourse(sc); break;
                case 6: deleteCourse(sc); break;
                case 7: enrol(sc); break;
                case 8: enterMarks(sc); break;
                case 9: viewByCriteria(sc); break;
                case 10: reportCard(sc); break;
                case 11: topPerformers(); break;
                case 12: System.out.println("Logged out."); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void studentMenu(Scanner sc, String username) throws IOException {
        while (true) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1. View profile\n2. View enrolled courses\n3. View grades\n4. Logout");
            System.out.print("Enter your choice: ");
            switch (readInt(sc)) {
                case 1: viewProfile(username); break;
                case 2: viewEnrolled(username); break;
                case 3: viewGrades(username); break;
                case 4: System.out.println("Logged out."); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- students ----------
    private static void addStudent(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Student name: "); String name = sc.nextLine();
        System.out.print("Registration number: "); String regNo = sc.nextLine();
        System.out.print("Department: "); String dept = sc.nextLine();
        System.out.print("Semester: "); String semester = sc.nextLine();
        System.out.print("Assign username: "); String username = sc.nextLine();
        System.out.print("Assign password: "); String password = sc.nextLine();
        appendCsv(STUDENTS, name, regNo, dept, semester, username, password);
        System.out.println("Student added successfully.");
    }

    private static void updateStudent(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Registration number to update: ");
        String regNo = sc.nextLine();
        List<String[]> rows = readCsv(STUDENTS);
        boolean found = false;
        for (String[] p : rows) {
            if (p.length >= 6 && p[1].equals(regNo)) {
                found = true;
                System.out.println("Current record: " + String.join(",", p));
                String[] labels = {"New name", "New department", "New semester", "New username", "New password"};
                int[] idx = {0, 2, 3, 4, 5};
                for (int i = 0; i < labels.length; i++) {
                    System.out.print(labels[i] + " (blank = keep): ");
                    String v = sc.nextLine();
                    if (!v.isEmpty()) p[idx[i]] = v;
                }
            }
        }
        if (!found) { System.out.println("Student not found."); return; }
        writeCsv(STUDENTS, rows);
        System.out.println("Student record updated.");
    }

    private static void deleteStudent(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Registration number to delete: ");
        String regNo = sc.nextLine();
        List<String[]> rows = readCsv(STUDENTS);
        boolean removed = rows.removeIf(p -> p.length >= 2 && p[1].equals(regNo));
        if (!removed) { System.out.println("Student not found."); return; }
        writeCsv(STUDENTS, rows);
        System.out.println("Student record deleted.");
    }

    // ---------- courses ----------
    private static void addCourse(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Course name: "); String name = sc.nextLine();
        System.out.print("Course code: "); String code = sc.nextLine();
        System.out.print("Credit hours: "); int credits = readInt(sc);
        appendCsv(COURSES, name, code, String.valueOf(credits));
        System.out.println("Course added successfully.");
    }

    private static void updateCourse(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Course code to update: ");
        String code = sc.nextLine();
        List<String[]> rows = readCsv(COURSES);
        boolean found = false;
        for (String[] p : rows) {
            if (p.length >= 3 && p[1].equalsIgnoreCase(code)) {
                found = true;
                System.out.println("Current record: " + String.join(",", p));
                System.out.print("New course name (blank = keep): ");
                String name = sc.nextLine();
                System.out.print("New credit hours (blank = keep): ");
                String credits = sc.nextLine();
                if (!name.isEmpty()) p[0] = name;
                if (!credits.isEmpty()) p[2] = credits;
            }
        }
        if (!found) { System.out.println("Course not found."); return; }
        writeCsv(COURSES, rows);
        System.out.println("Course updated.");
    }

    private static void deleteCourse(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Course code to delete: ");
        String code = sc.nextLine();
        List<String[]> rows = readCsv(COURSES);
        boolean removed = rows.removeIf(p -> p.length >= 2 && p[1].equalsIgnoreCase(code));
        if (!removed) { System.out.println("Course not found."); return; }
        writeCsv(COURSES, rows);
        System.out.println("Course deleted.");
    }

    private static String courseCodeByName(String name) throws IOException {
        for (String[] p : readCsv(COURSES)) {
            if (p.length >= 2 && p[0].equalsIgnoreCase(name)) return p[1];
        }
        return null;
    }

    // ---------- enrolment, marks, reports ----------
    private static void enrol(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Student username: "); String username = sc.nextLine().trim();
        System.out.print("Course name: "); String courseName = sc.nextLine().trim();
        String code = courseCodeByName(courseName);
        if (code == null) { System.out.println("Course not found."); return; }
        boolean exists = readCsv(STUDENTS).stream()
                .anyMatch(p -> p.length >= 5 && p[4].equals(username));
        if (!exists) { System.out.println("Student username not found."); return; }
        boolean already = readCsv(ENROLLMENTS).stream()
                .anyMatch(p -> p.length >= 2 && p[0].equals(username) && p[1].equalsIgnoreCase(code));
        if (already) { System.out.println("Already enrolled in this course."); return; }
        appendCsv(ENROLLMENTS, username, code);
        System.out.println("Student enrolled successfully.");
    }

    private static void enterMarks(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Student registration number: "); String regNo = sc.nextLine();
        System.out.print("Course name: "); String course = sc.nextLine();
        System.out.print("Marks (out of 100): "); int marks = readInt(sc);
        if (marks < 0 || marks > 100) { System.out.println("Marks must be 0-100."); return; }
        appendCsv(RESULTS, regNo, course, String.valueOf(marks), grade(marks));
        System.out.println("Marks entered. Grade: " + grade(marks));
    }

    private static void viewByCriteria(Scanner sc) throws IOException {
        System.out.println("View by: 1. Department  2. Semester  3. Course");
        System.out.print("Enter your choice: ");
        int choice = readInt(sc);
        sc.nextLine();
        List<String[]> students = readCsv(STUDENTS);
        boolean found = false;
        if (choice == 1 || choice == 2) {
            System.out.print(choice == 1 ? "Department: " : "Semester: ");
            String value = sc.nextLine().trim();
            int idx = (choice == 1) ? 2 : 3;
            for (String[] p : students) {
                if (p.length >= 6 && p[idx].equalsIgnoreCase(value)) {
                    printStudent(p); found = true;
                }
            }
        } else if (choice == 3) {
            System.out.print("Course name: ");
            String code = courseCodeByName(sc.nextLine().trim());
            if (code == null) { System.out.println("Course not found."); return; }
            Set<String> usernames = new HashSet<>();
            for (String[] e : readCsv(ENROLLMENTS)) {
                if (e.length >= 2 && e[1].equalsIgnoreCase(code)) usernames.add(e[0]);
            }
            for (String[] p : students) {
                if (p.length >= 6 && usernames.contains(p[4])) { printStudent(p); found = true; }
            }
        } else {
            System.out.println("Invalid choice.");
            return;
        }
        if (!found) System.out.println("No students found.");
    }

    private static void printStudent(String[] p) {
        System.out.println("Name: " + p[0] + ", Reg#: " + p[1] + ", Dept: " + p[2] + ", Semester: " + p[3]);
    }

    private static void reportCard(Scanner sc) throws IOException {
        sc.nextLine();
        System.out.print("Student registration number: ");
        String regNo = sc.nextLine();
        List<String> lines = new ArrayList<>();
        lines.add("Report Card for Registration Number: " + regNo);
        for (String[] p : readCsv(RESULTS)) {
            if (p.length >= 4 && p[0].equals(regNo)) {
                lines.add("Course: " + p[1] + ", Marks: " + p[2] + ", Grade: " + p[3]);
            }
        }
        if (lines.size() == 1) { System.out.println("No results found."); return; }
        Path out = DATA_DIR.resolve("ReportCard_" + regNo + ".txt");
        Files.write(out, lines);
        lines.forEach(System.out::println);
        System.out.println("Saved to " + out);
    }

    private static void topPerformers() throws IOException {
        Map<String, Integer> best = new HashMap<>();
        Map<String, List<String>> who = new HashMap<>();
        for (String[] p : readCsv(RESULTS)) {
            if (p.length < 3) continue;
            int marks = Integer.parseInt(p[2]);
            if (!best.containsKey(p[1]) || marks > best.get(p[1])) {
                best.put(p[1], marks);
                who.put(p[1], new ArrayList<>(Collections.singletonList(p[0])));
            } else if (marks == best.get(p[1])) {
                who.get(p[1]).add(p[0]);
            }
        }
        if (best.isEmpty()) { System.out.println("No results yet."); return; }
        best.forEach((course, marks) -> System.out.println(
                "Top in " + course + ": " + String.join(", ", who.get(course)) + " (" + marks + ")"));
    }

    // ---------- student views ----------
    private static String[] studentByUsername(String username) throws IOException {
        for (String[] p : readCsv(STUDENTS)) {
            if (p.length >= 6 && p[4].equals(username)) return p;
        }
        return null;
    }

    private static void viewProfile(String username) throws IOException {
        String[] p = studentByUsername(username);
        if (p == null) { System.out.println("Profile not found."); return; }
        System.out.println("----- Student Profile -----");
        System.out.println("Name: " + p[0] + "\nRegistration Number: " + p[1]
                + "\nDepartment: " + p[2] + "\nSemester: " + p[3] + "\nUsername: " + p[4]);
    }

    private static void viewEnrolled(String username) throws IOException {
        Set<String> codes = new HashSet<>();
        for (String[] e : readCsv(ENROLLMENTS)) {
            if (e.length >= 2 && e[0].equals(username)) codes.add(e[1]);
        }
        if (codes.isEmpty()) { System.out.println("Not enrolled in any courses."); return; }
        System.out.println("----- Enrolled Courses -----");
        for (String[] c : readCsv(COURSES)) {
            if (c.length >= 3 && codes.contains(c[1])) {
                System.out.println(c[0] + " (" + c[1] + "), Credit Hours: " + c[2]);
            }
        }
    }

    private static void viewGrades(String username) throws IOException {
        String[] student = studentByUsername(username);
        if (student == null) { System.out.println("Student not found."); return; }
        boolean found = false;
        for (String[] p : readCsv(RESULTS)) {
            if (p.length >= 4 && p[0].equals(student[1])) {
                System.out.println("Course: " + p[1] + ", Marks: " + p[2] + ", Grade: " + p[3]);
                found = true;
            }
        }
        if (!found) System.out.println("No grades found.");
    }
}
