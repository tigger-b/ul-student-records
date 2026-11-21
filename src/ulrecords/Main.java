
package ulrecords;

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

        StudentManager studentManager;

        try {
            studentManager = new StudentManager(repository);
        } catch (IOException e) {
            System.out.println("Could not load students: " + e.getMessage());
        return;
        }

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println("\n--- UL Student Records ---");
            System.out.println("1. View students");
            System.out.println("2. Add student");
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


                case "0":
                    System.out.println("Goodbye");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
