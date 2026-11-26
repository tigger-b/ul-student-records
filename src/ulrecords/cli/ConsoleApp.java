package ulrecords.cli;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import ulrecords.manager.StudentManager;
import ulrecords.model.Student;
import ulrecords.model.UserAccount;
import ulrecords.model.UserRole;
import ulrecords.service.AuthenticationService;

/** Menus and user input. Academic results features will be added by other members. */
public class ConsoleApp {
    private final StudentManager students;
    private final AuthenticationService accounts;
    private final Scanner scanner;

    public ConsoleApp(StudentManager students, AuthenticationService accounts, Scanner scanner) {
        this.students = students;
        this.accounts = accounts;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("=== UL Student Records System ===");
        try {
            while (true) {
                String username = ask("\nUsername (or quit): ");
                if (username.equalsIgnoreCase("quit")) return;
                String password = ask("Password: ");
                UserAccount user = accounts.login(username, password);
                if (user == null) {
                    System.out.println("Incorrect username or password.");
                    continue;
                }
                System.out.println("Logged in: " + user.getUsername() + " (" + user.getRole() + ")");
                if (user.getRole() == UserRole.ADMIN) adminMenu(user);
                else if (user.getRole() == UserRole.STUDENT) studentMenu(user);
                else staffMenu(user);
            }
        } catch (NoSuchElementException e) {
            // Input closed (for example, Ctrl+Z in the terminal).
        }
    }

    private void adminMenu(UserAccount user) {
        while (true) {
            System.out.println("\nADMIN | 1 View students  2 Add student  3 List accounts");
            System.out.println("        4 Add account    5 Reset password  0 Logout");
            switch (ask("Choice: ")) {
                case "1" -> listStudents();
                case "2" -> addStudent();
                case "3" -> listAccounts(user);
                case "4" -> addAccount(user);
                case "5" -> changePassword(user, true);
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void studentMenu(UserAccount user) {
        while (true) {
            System.out.println("\nSTUDENT | 1 My record  2 Change password  0 Logout");
            switch (ask("Choice: ")) {
                case "1" -> viewStudent(user, user.getStudentId());
                case "2" -> changePassword(user, false);
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void staffMenu(UserAccount user) {
        while (true) {
            System.out.println("\n" + user.getRole() + " | 1 Find student  2 Change password  0 Logout");
            switch (ask("Choice: ")) {
                case "1" -> viewStudent(user, ask("Student ID: "));
                case "2" -> changePassword(user, false);
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void listStudents() {
        for (Student student : students.getStudents()) student.printDetails();
    }

    private void viewStudent(UserAccount user, String id) {
        if (!accounts.canViewStudent(user, id)) {
            System.out.println("Access denied.");
            return;
        }
        Student student = students.findStudent(id);
        if (student == null) System.out.println("Student not found.");
        else student.printDetails();
    }

    private void addStudent() {
        String suggested = students.suggestStudentId();
        String input = ask("Suggested student ID " + suggested + " (Enter/1 to accept): ");
        String id = input.isEmpty() || input.equals("1") ? suggested : input;
        if (!students.isValidStudentId(id) || students.findStudent(id) != null) {
            System.out.println("Invalid or duplicate student ID.");
            return;
        }
        String first = ask("First name: ");
        String last = ask("Last name: ");
        if (first.isBlank() || last.isBlank()) {
            System.out.println("First and last name are required.");
            return;
        }
        try {
            students.addStudent(new Student(id, first, last, students.generateStudentEmail(id)));
            System.out.println("Student saved. Use Add account to create their login.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not add student: " + e.getMessage());
        }
    }

    private void listAccounts(UserAccount user) {
        for (UserAccount account : accounts.getAccounts(user)) {
            System.out.println(account.getUsername() + " | " + account.getRole() +
                    (account.getStudentId().isEmpty() ? "" : " | " + account.getStudentId()));
        }
    }

    private void addAccount(UserAccount admin) {
        UserRole role;
        try {
            role = UserRole.valueOf(ask("Role (ADMIN/STUDENT/FACULTY/EXAM_BOARD): ").toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown role.");
            return;
        }
        String id = "";
        String username;
        if (role == UserRole.STUDENT) {
            id = ask("Existing student ID: ");
            username = id;
        } else {
            username = ask("Username: ");
        }
        String password = ask("Password: ");
        try {
            accounts.addAccount(admin, username, password, role, id);
            System.out.println("Account saved.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not add account: " + e.getMessage());
        }
    }

    private void changePassword(UserAccount user, boolean admin) {
        String username = admin ? ask("Username: ") : user.getUsername();
        String newPassword = ask("New password: ");
        try {
            accounts.changePassword(user, username, newPassword);
            System.out.println("Password updated.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not change password: " + e.getMessage());
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
