package ulrecords.cli;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import ulrecords.manager.AcademicLinks;
import ulrecords.manager.ModuleManager;
import ulrecords.manager.ProgrammeManager;
import ulrecords.manager.RegistrationManager;
import ulrecords.manager.ResultManager;
import ulrecords.manager.StudentManager;
import ulrecords.model.BoardDecision;
import ulrecords.model.CourseModule;
import ulrecords.model.FacultyModule;
import ulrecords.model.Grade;
import ulrecords.model.ModuleResult;
import ulrecords.model.Programme;
import ulrecords.model.ProgrammeModule;
import ulrecords.model.Registration;
import ulrecords.model.Student;
import ulrecords.model.UserAccount;
import ulrecords.model.UserRole;
import ulrecords.repository.CsvTable;
import ulrecords.service.AcademicReviewService;
import ulrecords.service.AuthenticationService;
import ulrecords.service.QcaCalculator;
import ulrecords.service.TranscriptService;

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
    private final RegistrationManager registrations; // Student registrations
    private final AcademicLinks links; // Curriculum and faculty assignments
    private final ResultManager results; // Student module results
    private final TranscriptService transcripts; // Transcript generation
    private final AcademicReviewService reviews; // Progression and exam boards
    private final QcaCalculator qca; // QCA calculations
    private final Scanner scanner; // Used to read console input

    /**
     * Initialises the console application with the required
     * managers, authentication service and scanner.
     * @param students student manager
     * @param accounts authentication service
     * @param programmeManager programme manager
     * @param moduleManager module manager
     * @param registrations student registrations
     * @param links programme and faculty module links
     * @param results stored module results
     * @param transcripts transcript service
     * @param reviews progression and board reviews
     * @param qca QCA calculator
     * @param scanner scanner used for user input
     */
    public ConsoleApp(StudentManager students, AuthenticationService accounts,
                      ProgrammeManager programmeManager, ModuleManager moduleManager,
                      RegistrationManager registrations, AcademicLinks links, ResultManager results,
                      TranscriptService transcripts, AcademicReviewService reviews, QcaCalculator qca,
                      Scanner scanner) {
        this.students = students;
        this.accounts = accounts;
        this.programmeManager = programmeManager;
        this.moduleManager = moduleManager;
        this.registrations = registrations;
        this.links = links;
        this.results = results;
        this.transcripts = transcripts;
        this.reviews = reviews;
        this.qca = qca;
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
     * student, account, programme, module and registration management.
     * @param user currently logged-in administrator
     */
    private void adminMenu(UserAccount user) {
        while (true) {
            System.out.println("\nADMIN | 1 View students  2 Add student  3 List accounts");
            System.out.println("        4 Add account    5 Reset password");
            System.out.println("        6 View programmes  7 Add programme");
            System.out.println("        8 View modules     9 Add module");
            System.out.println("        10 Register student   11 View registrations");
            System.out.println("        12 Link module to programme   13 Assign faculty to module");
            System.out.println("        14 View curriculum   15 View faculty assignments   0 Logout");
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
                case "10" -> registerStudent();
                case "11" -> listRegistrations();
                case "12" -> linkModule();
                case "13" -> assignFaculty(user);
                case "14" -> listCurriculum();
                case "15" -> listFacultyAssignments(null);
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * Displays the student menu, allowing students to view
     * their own record, transcript and board reviews, and change their password.
     * @param user currently logged-in student
     */
    private void studentMenu(UserAccount user) {
        while (true) {
            System.out.println("\nSTUDENT | 1 My record  2 Change password  3 My transcript");
            System.out.println("          4 My progression status  5 My board reviews  0 Logout");
            switch (ask("Choice: ")) {
                case "1" -> viewStudent(user, user.getStudentId());
                case "2" -> changePassword(user, false);
                case "3" -> viewTranscript(user, user.getStudentId());
                case "4" -> viewProgression(user, user.getStudentId());
                case "5" -> listBoardDecisions(user.getStudentId());
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * Displays role-specific academic menus for faculty and examination board users.
     * @param user currently logged-in staff member
     */
    private void staffMenu(UserAccount user) {
        while (true) {
            System.out.println("\n" + user.getRole() + " | 1 Find student  2 Change password  3 View transcript");
            if (user.getRole() == UserRole.FACULTY) {
                System.out.println("        4 Submit result  5 Update result  6 My assigned modules  0 Logout");
            } else {
                System.out.println("        4 Hold exam board  5 Review saved decisions  6 Review progression/award  0 Logout");
            }
            switch (ask("Choice: ")) {
                case "1" -> viewStudent(user, ask("Student ID: "));
                case "2" -> changePassword(user, false);
                case "3" -> viewTranscript(user, ask("Student ID: "));
                case "4" -> {
                    if (user.getRole() == UserRole.FACULTY) recordResult(user, false);
                    else holdBoard();
                }
                case "5" -> {
                    if (user.getRole() == UserRole.FACULTY) recordResult(user, true);
                    else listBoardDecisions(null);
                }
                case "6" -> {
                    if (user.getRole() == UserRole.FACULTY) listFacultyAssignments(user.getUsername());
                    else viewProgression(user, ask("Student ID: "));
                }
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

        String name = ask("Programme Name: ");

        String code = ask("Programme Code: ");

        String level = ask("Level (Undergraduate/Postgraduate): ");

        int durationYears;
        try {
            durationYears = Integer.parseInt(ask("Duration (years): "));
        } catch (NumberFormatException e) {
            System.out.println("Invalid duration. Must be an integer.");
            return;
        }

        String type = ask("Programme Type (Taught/Research): ");

        String department = ask("Department: ");

        Programme newProgramme = new Programme(code, name, level, durationYears, type, department);

        try {
            for (String field : new String[] {code, name, level, type, department}) CsvTable.checkField(field);
            if (durationYears <= 0) throw new IllegalArgumentException("Duration must be positive.");
            if (!type.equalsIgnoreCase("Taught") && !type.equalsIgnoreCase("Research"))
                throw new IllegalArgumentException("Programme type must be Taught or Research.");
            if (programmeManager.addProgramme(newProgramme)) {
                System.out.println("Programme saved successfully.");
            } else {
                System.out.println("Programme code already exists.");
            }
        } catch (IOException | IllegalArgumentException e) {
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

        String moduleCode = ask("Module Code: ");

        String moduleName = ask("Module Name: ");

        int credits;
        try {
            credits = Integer.parseInt(ask("Credits: "));
        } catch (NumberFormatException e) {
            System.out.println("Invalid credits. Must be an integer.");
            return;
        }

        String semester = ask("Semester (Semester 1/Semester 2): ");

        CourseModule newModule = new CourseModule(moduleCode, moduleName, credits, semester);

        try {
            for (String field : new String[] {moduleCode, moduleName, semester}) CsvTable.checkField(field);
            if (credits <= 0) throw new IllegalArgumentException("Credits must be positive.");
            if (moduleManager.addModule(newModule)) {
                System.out.println("Module saved successfully.");
            } else {
                System.out.println("Module code already exists.");
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not save module: " + e.getMessage());
        }
    }

    /** Registers a student for one academic year and stage. */
    private void registerStudent() {
        try {
            String id = ask("Student ID: ");
            String programme = ask("Programme code: ");
            int year = Integer.parseInt(ask("Academic starting year (e.g. 2026): "));
            int stage = Integer.parseInt(ask("Year of study: "));
            registrations.register(id, programme, year, stage);
            System.out.println("Registration saved.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not register: " + e.getMessage());
        }
    }

    /** Displays all yearly registrations. */
    private void listRegistrations() {
        for (Registration r : registrations.getRegistrations()) {
            System.out.println(r.getStudentId() + " | " + r.getProgrammeCode() + " | "
                    + r.getAcademicYear() + " | Year " + r.getYearOfStudy());
        }
    }

    /** Adds an expected module to a programme stage. */
    private void linkModule() {
        try {
            String programme = ask("Programme code: ");
            String module = ask("Module code: ");
            int stage = Integer.parseInt(ask("Year of study: "));
            String semester = ask("Semester (AUT/SPR): ").toUpperCase(java.util.Locale.ROOT);
            links.addModule(programme, module, stage, semester);
            System.out.println("Module linked.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not link module: " + e.getMessage());
        }
    }

    /** Displays the configured curriculum. */
    private void listCurriculum() {
        for (ProgrammeModule link : links.getCurriculum()) {
            System.out.println(link.getProgrammeCode() + " | " + link.getModuleCode() + " | Year "
                    + link.getYearOfStudy() + " | " + link.getSemester());
        }
    }

    /** Assigns a module to an existing faculty account. */
    private void assignFaculty(UserAccount admin) {
        try {
            String username = ask("Faculty username: ");
            String module = ask("Module code: ");
            links.assignFaculty(admin, accounts, username, module);
            System.out.println("Faculty assigned.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not assign faculty: " + e.getMessage());
        }
    }

    /** Lists faculty assignments, optionally restricted to one username. */
    private void listFacultyAssignments(String username) {
        // Display all assignments for administrators or only the selected faculty member
        for (FacultyModule link : links.getFacultyAssignments()) {
            if (username == null || username.equalsIgnoreCase(link.getUsername())) {
                System.out.println(link.getUsername() + " | " + link.getModuleCode());
            }
        }
    }

    /** Collects a grade and lets the result manager validate and save it. */
    private void recordResult(UserAccount user, boolean update) {
        try {
            String id = ask("Student ID: ");
            String module = ask("Module code: ");
            String semester = ask("Semester (YYYY-AUT/YYYY-SPR): ").toUpperCase(java.util.Locale.ROOT);
            // Convert the entered grade into a Grade enum
            Grade grade = Grade.valueOf(ask("Grade (A1, A2, B1, B2, B3, C1, C2, C3, D1, F, NG): ")
                    .toUpperCase(java.util.Locale.ROOT));
            results.recordResult(user, id, module, semester, grade, update);
            System.out.println("Result saved.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not save result: " + e.getMessage());
        }
    }

    /** Displays only the requested student's results if permitted. */
    private void viewTranscript(UserAccount user, String id) {
        // Prevent students from accessing another student's transcript
        if (!accounts.canViewStudent(user, id)) { System.out.println("Access denied."); return; }
        Student student = students.findStudent(id);
        if (student == null) { System.out.println("Student not found."); return; }
        List<ModuleResult> studentResults = results.getResultsForStudent(id);
        if (studentResults.isEmpty()) { System.out.println("No results recorded."); return; }
        // Sort results by semester before displaying the transcript
        studentResults.sort(Comparator.comparing(ModuleResult::getSemester));
        transcripts.printTranscript(student, studentResults);
        // Display annual QCA once for each academic year
        List<Integer> years = new ArrayList<>();
        for (ModuleResult result : studentResults) {
            int year = Integer.parseInt(result.getSemester().substring(0, 4));
            if (!years.contains(year)) {
                years.add(year);
                System.out.printf("Academic year %d/%d QCA: %.2f%n", year, year + 1,
                        reviews.calculateYearQca(studentResults, year));
            }
        }
        // Show cumulative QCA separately for each programme attended.
        for (Registration registration : registrations.getRegistrations()) {
            if (registration.getStudentId().equals(id)) {
                System.out.printf("Programme %s through %d QCA: %.2f%n", registration.getProgrammeCode(),
                        registration.getAcademicYear(), qca.calculateQca(reviews.programmeResults(registration)));
            }
        }
    }

    /** Displays the current calculated progression and award eligibility. */
    private void viewProgression(UserAccount user, String id) {
        if (!accounts.canViewStudent(user, id)) { System.out.println("Access denied."); return; }
        try {
            int year = Integer.parseInt(ask("Academic starting year: "));
            Registration registration = registrations.findRegistration(id, year);
            if (registration == null) { System.out.println("Registration not found."); return; }
            System.out.println("Current progression: " + reviews.status(registration).getDescription());
            System.out.printf("Programme QCA: %.2f%n", qca.calculateQca(reviews.programmeResults(registration)));
            System.out.println("Award classification: " + reviews.award(registration));
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid year: " + e.getMessage());
        }
    }

    /** Runs the board for the chosen programme and academic year. */
    private void holdBoard() {
        try {
            String programme = ask("Programme code: ");
            int year = Integer.parseInt(ask("Academic starting year: "));
            reviews.holdBoard(programme, year);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not hold board: " + e.getMessage());
        }
    }

    /** Shows the saved board snapshot, not a live recalculation. */
    private void listBoardDecisions(String studentId) {
        // Display the saved board decisions rather than recalculating progression
        List<BoardDecision> decisions = reviews.getDecisions(studentId);
        if (decisions.isEmpty()) System.out.println("No board reviews saved.");
        for (BoardDecision decision : decisions) {
            System.out.printf("%s | %s | %d | QCA %.2f | %s | Award: %s%n",
                    decision.getStudentId(), decision.getProgrammeCode(), decision.getAcademicYear(),
                    decision.getQca(), decision.getStatus().getDescription(), decision.getAward());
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
