package ulrecords;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;
import ulrecords.cli.ConsoleApp;
import ulrecords.manager.StudentManager;
import ulrecords.repository.StudentCsvRepository;
import ulrecords.repository.UserAccountCsvRepository;
import ulrecords.service.AuthenticationService;

/** Starts the student records command-line application. */
public class Main {
    public static void main(String[] args) {
        try {
            StudentManager students = new StudentManager(
                    new StudentCsvRepository(Path.of("data", "students.csv")));
            AuthenticationService accounts = new AuthenticationService(
                    new UserAccountCsvRepository(Path.of("data", "accounts.csv")), students);
            try (Scanner scanner = new Scanner(System.in)) {
                new ConsoleApp(students, accounts, scanner).run();
            }
        } catch (IOException e) {
            System.out.println("Could not read or save CSV data: " + e.getMessage());
        }
    }
}
