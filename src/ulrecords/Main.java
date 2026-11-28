package ulrecords;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;
import ulrecords.cli.ConsoleApp;
import ulrecords.manager.ModuleManager;
import ulrecords.manager.ProgrammeManager;
import ulrecords.manager.StudentManager;
import ulrecords.repository.ModuleCsvRepository;
import ulrecords.repository.ProgrammeCsvRepository;
import ulrecords.repository.StudentCsvRepository;
import ulrecords.repository.UserAccountCsvRepository;
import ulrecords.service.AuthenticationService;

/**
 * Keeps everything together
 * Initialises the required managers and repositories
 * before starting the command-line application.
 * @author Robert McGarvey
 * @version 25 Nov 2026 
 */

public class Main {

    /**
     * Starts the student records application.
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        try {

            // Initialise student management and load student records
            StudentManager students = new StudentManager(
                    new StudentCsvRepository(Path.of("data", "students.csv")));

            // Initialise user accounts and authentication        
            AuthenticationService accounts = new AuthenticationService(
                    new UserAccountCsvRepository(Path.of("data", "accounts.csv")), students);

            // Initialise programme management        
            ProgrammeManager programmes = new ProgrammeManager(
                    new ProgrammeCsvRepository(Path.of("data", "programmes.csv")));

            // Initialise module management        
            ModuleManager modules = new ModuleManager(
                    new ModuleCsvRepository(Path.of("data", "modules.csv")));

            // Start the console application and close the scanner on exit        
            try (Scanner scanner = new Scanner(System.in)) {
                new ConsoleApp(students, accounts, programmes, modules, scanner).run();
            }
        } catch (IOException e) {
            // Handle errors when accessing CSV files
            System.out.println("Could not read or save CSV data: " + e.getMessage());
        }
    }
}
