import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Student Management System: Programming Fundamentals terminal project.
 *
 * Admin   : manage students, courses, enrolments, marks and reports.
 * Student : view profile, courses, grades and GPA; change password.
 *
 * Data is stored as comma-separated text files in sms_data/.
 * The registration number identifies a student and the course code identifies a course.
 * Demo admin login: admin / 12345. Passwords are stored as plain text (demo only).
 */
public class StudentManagementSystem {

    private static final Path DATA_DIR = Paths.get("sms_data");
    private static final Path STUDENTS = DATA_DIR.resolve("students.txt");       // name,regNo,dept,semester,username,password
    private static final Path COURSES = DATA_DIR.resolve("courses.txt");         // name,code,credits
    private static final Path ENROLLMENTS = DATA_DIR.resolve("enrollments.txt"); // regNo,code
    private static final Path RESULTS = DATA_DIR.resolve("results.txt");         // regNo,code,marks

    // column positions
    private static final int NAME = 0, REG = 1, DEPT = 2, SEM = 3, USER = 4, PASS = 5;
    private static final int CNAME = 0, CODE = 1, CREDITS = 2;

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Files.createDirectories(DATA_DIR);
            for (Path f : Arrays.asList(STUDENTS, COURSES, ENROLLMENTS, RESULTS)) {
                if (!Files.exists(f)) Files.createFile(f);
            }
        } catch (IOException e) {
            System.out.println("Cannot create data files: " + e.getMessage());
            return;
        }

        System.out.println("Welcome to the Student Management System");
        while (true) {
            System.out.println("\n1. Admin\n2. Student\n3. Exit");
            int choice = readInt("Enter your choice: ", 1, 3);
            if (choice == 3) break;
            try {
                if (choice == 1) {
                    if (adminLogin()) adminMenu();
                } else {
                    String regNo = studentLogin();
                    if (regNo != null) studentMenu(regNo);
                }
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    // ================= input =================
    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {            // input closed (Ctrl+D / Ctrl+Z)
            System.out.println("\nInput closed. Goodbye!");
            System.exit(0);
        }
        return sc.nextLine();
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt).trim();
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // fall through to the message below
            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    /** Required text with no commas, because commas separate the columns in the files. */
    private static String readText(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            if (!text.isEmpty() && !text.contains(",")) return text;
            System.out.println("This cannot be empty or contain a comma.");
        }
    }

    /** Like readText, but a blank answer keeps the old value. */
    private static String readOptional(String label, String old) {
        while (true) {
            String text = readLine(label + " [" + old + "] (blank = keep): ").trim();
            if (text.isEmpty()) return old;
            if (!text.contains(",")) return text;
            System.out.println("Commas are not allowed.");
        }
    }

    private static boolean confirm(String question) {
        return readLine(question + " (y/n): ").trim().equalsIgnoreCase("y");
    }

    private static String readNewPassword() {
        while (true) {
            String password = readLine("New password (at least 4 characters): ");
            if (password.length() >= 4 && !password.contains(",")) return password;
            System.out.println("Use at least 4 characters and no commas.");
        }
    }

    // ================= files =================
    private static List<String[]> load(Path file, int columns) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            if (line.trim().isEmpty()) continue;
            String[] row = line.split(",", -1);
            // stop instead of silently losing a damaged line on the next save
            if (row.length != columns) throw new IOException("Damaged line in " + file + ": " + line);
            rows.add(row);
        }
        return rows;
    }

    private static List<String[]> students() throws IOException { return load(STUDENTS, 6); }
    private static List<String[]> courses() throws IOException { return load(COURSES, 3); }
    private static List<String[]> enrollments() throws IOException { return load(ENROLLMENTS, 2); }
    private static List<String[]> results() throws IOException { return load(RESULTS, 3); }

    /** Writes to a temporary file first, so a failed write does not destroy the old data. */
    private static void save(Path file, List<String[]> rows) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String[] row : rows) lines.add(String.join(",", row));
        Path temp = DATA_DIR.resolve("temp.txt");
        Files.write(temp, lines);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private static String[] find(List<String[]> rows, int column, String value) {
        for (String[] row : rows) {
            if (row[column].equalsIgnoreCase(value)) return row;
        }
        return null;
    }

    // ================= login =================
    private static boolean adminLogin() {
        for (int left = 2; left >= 0; left--) {
            String username = readLine("Admin username: ").trim();
            String password = readLine("Admin password: ");
            if (username.equals("admin") && password.equals("12345")) return true;
            System.out.println("Wrong username or password. Attempts left: " + left);
        }
        return false;
    }

    private static String studentLogin() throws IOException {
        for (int left = 2; left >= 0; left--) {
            String username = readLine("Username: ").trim();
            String password = readLine("Password: ");
            String[] s = find(students(), USER, username);
            if (s != null && s[PASS].equals(password)) return s[REG];
            System.out.println("Wrong username or password. Attempts left: " + left);
        }
        return null;
    }

    // ================= menus =================
    private static void adminMenu() throws IOException {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println(" 1. Add student        2. Update student     3. Delete student");
            System.out.println(" 4. Add course         5. Update course      6. Delete course");
            System.out.println(" 7. Enrol student      8. Enter marks        9. View students");
            System.out.println("10. Save report card  11. Top performers    12. List courses");
            System.out.println("13. Logout");
            switch (readInt("Enter your choice: ", 1, 13)) {
                case 1: addStudent(); break;
                case 2: updateStudent(); break;
                case 3: deleteStudent(); break;
                case 4: addCourse(); break;
                case 5: updateCourse(); break;
                case 6: deleteCourse(); break;
                case 7: enrol(); break;
                case 8: enterMarks(); break;
                case 9: viewStudents(); break;
                case 10: reportCard(); break;
                case 11: topPerformers(); break;
                case 12: listCourses(); break;
                default: return;
            }
        }
    }

    private static void studentMenu(String regNo) throws IOException {
        while (true) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1. Profile\n2. Enrolled courses\n3. Grades and GPA\n4. Change password\n5. Logout");
            switch (readInt("Enter your choice: ", 1, 5)) {
                case 1: viewProfile(regNo); break;
                case 2: viewEnrolled(regNo); break;
                case 3: resultLines(regNo).forEach(System.out::println); break;
                case 4: changePassword(regNo); break;
                default: return;
            }
        }
    }

    // ================= students =================
    private static void addStudent() throws IOException {
        List<String[]> rows = students();
        String name = readText("Name: ");
        String regNo = readText("Registration number (e.g. FA23/001): ");
        if (!regNo.matches("[A-Za-z0-9/-]+")) {
            System.out.println("Use only letters, digits, '-' and '/'.");
            return;
        }
        if (find(rows, REG, regNo) != null) { System.out.println("Registration number already exists."); return; }
        String dept = readText("Department: ");
        String semester = String.valueOf(readInt("Semester (1-12): ", 1, 12));
        String username = readText("Username: ");
        if (find(rows, USER, username) != null) { System.out.println("Username already taken."); return; }
        rows.add(new String[] {name, regNo, dept, semester, username, readNewPassword()});
        save(STUDENTS, rows);
        System.out.println("Student added.");
    }

    private static void updateStudent() throws IOException {
        List<String[]> rows = students();
        String[] s = find(rows, REG, readText("Registration number: "));
        if (s == null) { System.out.println("Student not found."); return; }
        s[NAME] = readOptional("Name", s[NAME]);
        s[DEPT] = readOptional("Department", s[DEPT]);
        if (confirm("Change semester?")) s[SEM] = String.valueOf(readInt("Semester (1-12): ", 1, 12));
        String username = readOptional("Username", s[USER]);
        String[] other = find(rows, USER, username);
        if (other != null && other != s) { System.out.println("Username already taken. Nothing changed."); return; }
        s[USER] = username;
        if (confirm("Reset password?")) s[PASS] = readNewPassword();
        save(STUDENTS, rows);
        System.out.println("Student updated.");
    }

    private static void deleteStudent() throws IOException {
        List<String[]> rows = students();
        String[] s = find(rows, REG, readText("Registration number: "));
        if (s == null) { System.out.println("Student not found."); return; }
        if (!confirm("Delete " + s[NAME] + " with all enrolments and marks?")) return;
        String regNo = s[REG];
        rows.remove(s);
        save(STUDENTS, rows);
        removeLinked(0, regNo);
        System.out.println("Student deleted.");
    }

    /** Removes matching enrolments and results. Column 0 = student, column 1 = course. */
    private static void removeLinked(int column, String key) throws IOException {
        List<String[]> e = enrollments();
        e.removeIf(row -> row[column].equalsIgnoreCase(key));
        save(ENROLLMENTS, e);
        List<String[]> r = results();
        r.removeIf(row -> row[column].equalsIgnoreCase(key));
        save(RESULTS, r);
    }

    private static void viewStudents() throws IOException {
        System.out.println("1. All  2. By department  3. By semester  4. By course");
        int choice = readInt("Enter your choice: ", 1, 4);
        String value = "";
        if (choice == 2) value = readText("Department: ");
        if (choice == 3) value = String.valueOf(readInt("Semester: ", 1, 12));
        if (choice == 4) value = readText("Course code: ");

        boolean found = false;
        List<String[]> enrolled = enrollments();
        for (String[] s : students()) {
            boolean match = choice == 1
                    || (choice == 2 && s[DEPT].equalsIgnoreCase(value))
                    || (choice == 3 && s[SEM].equals(value))
                    || (choice == 4 && isEnrolled(enrolled, s[REG], value));
            if (match) {
                System.out.println(s[REG] + " | " + s[NAME] + " | " + s[DEPT] + " | Semester " + s[SEM]);
                found = true;
            }
        }
        if (!found) System.out.println("No students found.");
    }

    // ================= courses =================
    private static void addCourse() throws IOException {
        List<String[]> rows = courses();
        String name = readText("Course name: ");
        String code = readText("Course code: ").toUpperCase();
        if (find(rows, CODE, code) != null) { System.out.println("Course code already exists."); return; }
        rows.add(new String[] {name, code, String.valueOf(readInt("Credit hours (1-6): ", 1, 6))});
        save(COURSES, rows);
        System.out.println("Course added.");
    }

    private static void updateCourse() throws IOException {
        List<String[]> rows = courses();
        String[] c = find(rows, CODE, readText("Course code: "));
        if (c == null) { System.out.println("Course not found."); return; }
        c[CNAME] = readOptional("Course name", c[CNAME]);
        if (confirm("Change credit hours?")) c[CREDITS] = String.valueOf(readInt("Credit hours (1-6): ", 1, 6));
        save(COURSES, rows);
        System.out.println("Course updated.");
    }

    private static void deleteCourse() throws IOException {
        List<String[]> rows = courses();
        String[] c = find(rows, CODE, readText("Course code: "));
        if (c == null) { System.out.println("Course not found."); return; }
        if (!confirm("Delete " + c[CNAME] + " with all enrolments and marks?")) return;
        String code = c[CODE];
        rows.remove(c);
        save(COURSES, rows);
        removeLinked(1, code);
        System.out.println("Course deleted.");
    }

    private static void listCourses() throws IOException {
        List<String[]> rows = courses();
        if (rows.isEmpty()) System.out.println("No courses yet.");
        for (String[] c : rows) {
            System.out.println(c[CODE] + " | " + c[CNAME] + " | " + c[CREDITS] + " credit hours");
        }
    }

    // ================= enrolment and marks =================
    private static boolean isEnrolled(List<String[]> rows, String regNo, String code) {
        for (String[] e : rows) {
            if (e[0].equalsIgnoreCase(regNo) && e[1].equalsIgnoreCase(code)) return true;
        }
        return false;
    }

    private static void enrol() throws IOException {
        String[] s = find(students(), REG, readText("Registration number: "));
        if (s == null) { System.out.println("Student not found."); return; }
        String[] c = find(courses(), CODE, readText("Course code: "));
        if (c == null) { System.out.println("Course not found."); return; }
        List<String[]> rows = enrollments();
        if (isEnrolled(rows, s[REG], c[CODE])) { System.out.println("Already enrolled."); return; }
        rows.add(new String[] {s[REG], c[CODE]});
        save(ENROLLMENTS, rows);
        System.out.println(s[NAME] + " enrolled in " + c[CNAME] + ".");
    }

    private static void enterMarks() throws IOException {
        String regNo = readText("Registration number: ");
        String code = readText("Course code: ");
        if (!isEnrolled(enrollments(), regNo, code)) {
            System.out.println("This student is not enrolled in this course.");
            return;
        }
        String[] s = find(students(), REG, regNo);
        String[] c = find(courses(), CODE, code);
        if (s == null || c == null) { System.out.println("Student or course not found."); return; }
        int marks = readInt("Marks (0-100): ", 0, 100);
        List<String[]> rows = results();
        // replace an old result instead of adding a duplicate
        rows.removeIf(r -> r[0].equalsIgnoreCase(s[REG]) && r[1].equalsIgnoreCase(c[CODE]));
        rows.add(new String[] {s[REG], c[CODE], String.valueOf(marks)});
        save(RESULTS, rows);
        System.out.println("Saved. Grade: " + grade(marks));
    }

    private static String grade(int marks) {
        if (marks >= 85) return "A";
        if (marks >= 70) return "B";
        if (marks >= 55) return "C";
        if (marks >= 40) return "D";
        return "F";
    }

    private static int gradePoint(int marks) {
        if (marks >= 85) return 4;
        if (marks >= 70) return 3;
        if (marks >= 55) return 2;
        if (marks >= 40) return 1;
        return 0;
    }

    // ================= reports =================
    /** Result lines plus GPA weighted by credit hours. */
    private static List<String> resultLines(String regNo) throws IOException {
        List<String> lines = new ArrayList<>();
        List<String[]> courseRows = courses();
        int points = 0, credits = 0;
        for (String[] r : results()) {
            String[] c = find(courseRows, CODE, r[1]);
            if (!r[0].equalsIgnoreCase(regNo) || c == null) continue;
            int marks = Integer.parseInt(r[2]);
            int hours = Integer.parseInt(c[CREDITS]);
            points += gradePoint(marks) * hours;
            credits += hours;
            lines.add(c[CODE] + " " + c[CNAME] + " | Marks: " + marks + " | Grade: " + grade(marks));
        }
        if (credits == 0) lines.add("No results yet.");
        else lines.add(String.format("GPA (graded courses): %.2f", (double) points / credits));
        return lines;
    }

    private static void reportCard() throws IOException {
        String[] s = find(students(), REG, readText("Registration number: "));
        if (s == null) { System.out.println("Student not found."); return; }
        List<String> lines = new ArrayList<>();
        lines.add("REPORT CARD");
        lines.add("Name: " + s[NAME] + " | Reg#: " + s[REG]);
        lines.add("Department: " + s[DEPT] + " | Semester: " + s[SEM]);
        lines.addAll(resultLines(s[REG]));
        Path out = DATA_DIR.resolve("ReportCard_" + s[REG].replace('/', '_') + ".txt");
        Files.write(out, lines);
        lines.forEach(System.out::println);
        System.out.println("Saved to " + out);
    }

    private static void topPerformers() throws IOException {
        List<String[]> resultRows = results();
        List<String[]> studentRows = students();
        boolean any = false;
        for (String[] c : courses()) {
            int best = -1;
            List<String> names = new ArrayList<>();
            for (String[] r : resultRows) {
                if (!r[1].equalsIgnoreCase(c[CODE])) continue;
                int marks = Integer.parseInt(r[2]);
                if (marks > best) { best = marks; names.clear(); }
                if (marks == best) {
                    String[] s = find(studentRows, REG, r[0]);
                    names.add(s == null ? r[0] : s[NAME] + " (" + r[0] + ")");
                }
            }
            if (best >= 0) {
                System.out.println(c[CNAME] + ": " + String.join(", ", names) + " with " + best);
                any = true;
            }
        }
        if (!any) System.out.println("No results yet.");
    }

    // ================= student views =================
    private static void viewProfile(String regNo) throws IOException {
        String[] s = find(students(), REG, regNo);
        if (s == null) { System.out.println("Profile not found."); return; }
        System.out.println("Name: " + s[NAME] + "\nReg#: " + s[REG] + "\nDepartment: " + s[DEPT]
                + "\nSemester: " + s[SEM] + "\nUsername: " + s[USER]);
    }

    private static void viewEnrolled(String regNo) throws IOException {
        List<String[]> enrolled = enrollments();
        boolean found = false;
        for (String[] c : courses()) {
            if (isEnrolled(enrolled, regNo, c[CODE])) {
                System.out.println(c[CODE] + " | " + c[CNAME] + " | " + c[CREDITS] + " credit hours");
                found = true;
            }
        }
        if (!found) System.out.println("Not enrolled in any courses.");
    }

    private static void changePassword(String regNo) throws IOException {
        List<String[]> rows = students();
        String[] s = find(rows, REG, regNo);
        if (s == null || !s[PASS].equals(readLine("Current password: "))) {
            System.out.println("Wrong password.");
            return;
        }
        s[PASS] = readNewPassword();
        save(STUDENTS, rows);
        System.out.println("Password changed.");
    }
}
