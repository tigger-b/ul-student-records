
package ulrecords;

import ulrecords.manager.ProgrammeManager;
import ulrecords.manager.ModuleManager;

import ulrecords.model.Programme;
import ulrecords.model.CourseModule;

import ulrecords.repository.ProgrammeCsvRepository;
import ulrecords.repository.ModuleCsvRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;
import ulrecords.manager.StudentManager;
import ulrecords.model.Student;
import ulrecords.repository.StudentCsvRepository;

public class Main {

    public static void main(String[] args) {

        StudentCsvRepository repository =
            new StudentCsvRepository(Path.of("data", "students.csv"));

        ProgrammeCsvRepository programmeRepository =
            new ProgrammeCsvRepository(Path.of("data", "programmes.csv"));


        ModuleCsvRepository moduleRepository =
            new ModuleCsvRepository(Path.of("data", "modules.csv"));

        StudentManager studentManager;
        ProgrammeManager programmeManager;
        ModuleManager moduleManager;

    

        try {
            studentManager = new StudentManager(repository);
            programmeManager = new ProgrammeManager(programmeRepository);
            moduleManager = new ModuleManager(moduleRepository);
        } catch (IOException e) {
            System.out.println("Could not load students: " + e.getMessage());
        return;
        }

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println("\n--- UL Student Records ---");
            System.out.println("1. View students");
            System.out.println("2. Add student");
            System.out.println("3. View programmes");
            System.out.println("4. Add programme");
            System.out.println("5. View modules");
            System.out.println("6. Add module");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                     System.out.println("\n--- Student Records ---");

                    for (Student student : studentManager.getStudents()) {
                        student.printDetails();
                    }

                    break;

                
            case "2": {

                System.out.println("\n--- Add Student ---");

                // Suggest an ID
                String suggestedId;

                try {
                    suggestedId = studentManager.suggestStudentId();
                } catch (IllegalStateException e) {
                    System.out.println(e.getMessage());
                    break;
                }

                System.out.println("Suggested Student ID: " + suggestedId);
                System.out.print("Press Enter or 1 to accept, or enter another ID: ");

                String input = scanner.nextLine().trim();

                String id;

                if (input.isEmpty() || input.equals("1")) {
                    id = suggestedId;
                } else {
                    id = input;
                }

                // Check ID format
                if (!studentManager.isValidStudentId(id)) {
                    System.out.println("Invalid ID. Must contain exactly 8 digits.");
                    break;
                }

                // Check for duplicate ID
                if (studentManager.findStudent(id) != null) {
                    System.out.println("Student ID already exists.");
                    break;
                }

                // Get student details
                System.out.print("First name: ");
                String first = scanner.nextLine().trim();

                System.out.print("Last name: ");
                String last = scanner.nextLine().trim();

                if (first.isBlank() || last.isBlank()) {
                    System.out.println("First and last names are required.");
                    break;
                }

                // Generate email automatically
                String email = studentManager.generateStudentEmail(id);

                System.out.println("\nStudent ID: " + id);
                System.out.println("Student Email: " + email);

                // Create student and save
                Student newStudent = new Student(id, first, last, email);

                try {
                    if (studentManager.addStudent(newStudent)) {
                        System.out.println("Student saved successfully.");
                    } else {
                        System.out.println("Student ID already exists.");
                    }
                } catch (IOException e) {
                    System.out.println("Could not save student: " + e.getMessage());
                }

                break;
            }
            case "3":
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
                    break;
                case "4": {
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
                        break;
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

                    break;
                }
                case "5":
                    System.out.println("\n--- Modules ---");

                    for (CourseModule module : moduleManager.getModules()) {
                        System.out.println(
                            module.getModuleCode() + " - " +
                            module.getModuleName() + " - " +
                            module.getCredits() + " credits - " +
                            module.getSemester()
                        );
                    }
                    break;
                    case "6": {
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
                        break;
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

                    break;
                }


                case "0":
                    System.out.println("Goodbye");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
