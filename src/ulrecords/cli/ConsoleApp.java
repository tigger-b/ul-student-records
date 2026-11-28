package ulrecords.cli;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import ulrecords.manager.ModuleManager;
import ulrecords.manager.ProgrammeManager;
import ulrecords.manager.StudentManager;
import ulrecords.model.CourseModule;
import ulrecords.model.Programme;
import ulrecords.model.Student;
import ulrecords.model.UserAccount;
import ulrecords.model.UserRole;
import ulrecords.service.AuthenticationService;

/**
 * Handles user interaction through the command-line interface.
 * Displays menus based on the user's role and passes user
 * requests to the relevant managers and services.
 * @author Robert McGarvey
 * @version 28 Nov 2026 
 */
public class ConsoleApp {
    private final StudentManager students; // Student record management
    private final AuthenticationService accounts; // Account management and user permissions
    private final ProgrammeManager programmeManager; // Programme management
    private final ModuleManager moduleManager; // Module management
    private final Scanner scanner; // Used to read console input

    /**
     * Initialises the console application with the required
     * managers, authentication service and scanner.
     * @param students student manager
     * @param accounts authentication service
     * @param programmeManager programme manager
     * @param moduleManager module manager
     * @param scanner scanner used for user input
     */
    public ConsoleApp(StudentManager students, AuthenticationService accounts,
                      ProgrammeManager programmeManager, ModuleManager moduleManager, Scanner scanner) {
        this.students = students;
        this.accounts = accounts;
        this.programmeManager = programmeManager;
        this.moduleManager = moduleManager;
        this.scanner = scanner;
    }

    /**
     * Displays the login screen and opens the relevant menu
     * depending on the authenticated user's role.
     * Continues running until the user chooses to quit.
     */
    public void run() {
        System.out.println("=== UL Student Records System ===");
        try {
            // Continue displaying the login screen until the user quits
            while (true) {
                String username = ask("\nUsername (or quit): ");
                if (username.equalsIgnoreCase("quit")) return;
                String password = ask("Password: ");
                UserAccount user = accounts.login(username, password); // Check the entered login details

                if (user == null) { // Return to the login screen if authentication fails
                    System.out.println("Incorrect username or password.");
                    continue;
                }

                System.out.println("Logged in: " + user.getUsername() + " (" + user.getRole() + ")");

                if (user.getRole() == UserRole.ADMIN) adminMenu(user); // Open the appropriate menu based on the user's role
                else if (user.getRole() == UserRole.STUDENT) studentMenu(user);
                else staffMenu(user);
            }
        } catch (NoSuchElementException e) {
            // Input closed (for example, Ctrl+Z in the terminal).
        }
    }

    /**
     * Displays the administrator menu, providing access to
     * student, account, programme and module management.
     * @param user currently logged-in administrator
     */
    private void adminMenu(UserAccount user) {
        while (true) {
            System.out.println("\nADMIN | 1 View students  2 Add student  3 List accounts");
            System.out.println("        4 Add account    5 Reset password");
            System.out.println("        6 View programmes  7 Add programme");
            System.out.println("        8 View modules     9 Add module  0 Logout");
            switch (ask("Choice: ")) {
                case "1" -> listStudents();
                case "2" -> addStudent();
                case "3" -> listAccounts(user);
                case "4" -> addAccount(user);
                case "5" -> changePassword(user, true);
                case "6" -> listProgrammes();
                case "7" -> addProgramme();
                case "8" -> listModules();
                case "9" -> addModule();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * Displays the student menu, allowing students to view
     * their own record and change their password.
     * @param user currently logged-in student
     */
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

    /**
     * Displays the menu for faculty and examination board users.
     * @param user currently logged-in staff member
     */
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

    /**
     * Displays all student records currently stored in the system.
     */
    private void listStudents() {
        for (Student student : students.getStudents()) student.printDetails();
    }

    /**
     * Displays an individual students record if the current
     * user has the required permissions.
     * @param user currently logged-in user
     * @param id ID of the student to be displayed
     */
    private void viewStudent(UserAccount user, String id) {
        // Check whether the user is permitted to access this student
        if (!accounts.canViewStudent(user, id)) {
            System.out.println("Access denied.");
            return;
        }
        Student student = students.findStudent(id);
        if (student == null) System.out.println("Student not found.");
        else student.printDetails();
    }

    /**
     * Collects the information required to create a new student.
     * Suggests a student ID and automatically generates their email.
     */
    private void addStudent() {
        // Suggest the next available student ID
        String suggested = students.suggestStudentId();

        // Accept the suggested ID or use the manually entered ID
        String input = ask("Suggested student ID " + suggested + " (Enter/1 to accept): ");

        String id = input.isEmpty() || input.equals("1") ? suggested : input;

        // Check the ID format and prevent duplicate student IDs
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
            // Create the student with their generated university email
            students.addStudent(new Student(id, first, last, students.generateStudentEmail(id)));
            System.out.println("Student saved. Use Add account to create their login.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not add student: " + e.getMessage());
        }
    }

    /**
     * Displays existing user accounts without displaying passwords.
     * @param user currently logged-in administrator
     */
    private void listAccounts(UserAccount user) {
        for (UserAccount account : accounts.getAccounts(user)) {
            System.out.println(account.getUsername() + " | " + account.getRole() +
                    (account.getStudentId().isEmpty() ? "" : " | " + account.getStudentId()));
        }
    }

    /**
     * Collects account details and creates a new user account.
     * Student accounts must be linked to an existing student record.
     * @param admin administrator creating the account
     */
    private void addAccount(UserAccount admin) {
        UserRole role; // Convert the entered role into a UserRole enum value
        try {
            role = UserRole.valueOf(ask("Role (ADMIN/STUDENT/FACULTY/EXAM_BOARD): ").toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown role.");
            return;
        }
        String id = "";
        String username;

        // Student accounts use their student ID as their username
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

    /**
     * Allows a user to change their password or an administrator
     * to reset another user's password.
     * @param user currently logged-in user
     * @param admin whether the administrator reset option is being used
     */
    private void changePassword(UserAccount user, boolean admin) {
        // Administrators enter a username, other users use their own
        String username = admin ? ask("Username: ") : user.getUsername();
        String newPassword = ask("New password: ");
        try {
            accounts.changePassword(user, username, newPassword);
            System.out.println("Password updated.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not change password: " + e.getMessage());
        }
    }

    /**
     * Displays all programmes currently stored in the system,
     * including their level, duration, type and department.
     */
    private void listProgrammes() {
        System.out.println("\n--- Programmes ---");

        for (Programme programme : programmeManager.getProgrammes()) {
            System.out.println(
                programme.getProgrammeCode() + " - " +
                programme.getProgrammeName() + " - " +
                programme.getLevel() + " - " +
                programme.getDurationYears() + " years - " +
                programme.getProgrammeType() + " - " +
                programme.getDepartment()
            );
        }
    }

    /**
     * Collects programme details and passes the new programme
     * to the programme manager for saving.
     */
    private void addProgramme() {
        System.out.println("\n--- Add Programme ---");

        System.out.print("Programme Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Programme Code: ");
        String code = scanner.nextLine().trim();

        System.out.print("Level: ");
        String level = scanner.nextLine().trim();

        System.out.print("Duration (years): ");
        int durationYears;
        try {
            durationYears = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid duration. Must be an integer.");
            return;
        }

        System.out.print("Programme Type: ");
        String type = scanner.nextLine().trim();

        System.out.print("Department: ");
        String department = scanner.nextLine().trim();

        Programme newProgramme = new Programme(code, name, level, durationYears, type, department);

        try {
            if (programmeManager.addProgramme(newProgramme)) {
                System.out.println("Programme saved successfully.");
            } else {
                System.out.println("Programme code already exists.");
            }
        } catch (IOException e) {
            System.out.println("Could not save programme: " + e.getMessage());
        }
    }

    /**
     * Displays all modules, including their code, name,
     * credit value and semester.
     */
    private void listModules() {
        System.out.println("\n--- Modules ---");

        for (CourseModule module : moduleManager.getModules()) {
            System.out.println(
                module.getModuleCode() + " - " +
                module.getModuleName() + " - " +
                module.getCredits() + " credits - " +
                module.getSemester()
            );
        }
    }

    /**
     * Collects module details and passes the new module
     * to the module manager for saving.
     */
    private void addModule() {
        System.out.println("\n--- Add Module ---");

        System.out.print("Module Code: ");
        String moduleCode = scanner.nextLine().trim();

        System.out.print("Module Name: ");
        String moduleName = scanner.nextLine().trim();

        System.out.print("Credits: ");
        int credits;
        try {
            credits = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid credits. Must be an integer.");
            return;
        }

        System.out.print("Semester: ");
        String semester = scanner.nextLine().trim();

        CourseModule newModule = new CourseModule(moduleCode, moduleName, credits, semester);

        try {
            if (moduleManager.addModule(newModule)) {
                System.out.println("Module saved successfully.");
            } else {
                System.out.println("Module code already exists.");
            }
        } catch (IOException e) {
            System.out.println("Could not save module: " + e.getMessage());
        }
    }

    /**
     * Displays a prompt and reads a line of input from the user.
     * @param prompt message displayed to the user
     * @return entered text with surrounding whitespace removed
     */
    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
