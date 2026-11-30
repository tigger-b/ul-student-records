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
import ulrecords.manager.RegistrationManager;
import ulrecords.manager.ResultManager;
import ulrecords.manager.AcademicLinks;
import ulrecords.repository.RegistrationCsvRepository;
import ulrecords.repository.ResultCsvRepository;
import ulrecords.repository.ProgrammeModuleCsvRepository;
import ulrecords.repository.FacultyModuleCsvRepository;
import ulrecords.repository.BoardDecisionCsvRepository;
import ulrecords.service.QcaCalculator;
import ulrecords.service.TranscriptService;
import ulrecords.service.AcademicReviewService;

/**
 * Keeps everything together
 * Initialises the required managers and repositories
 * before starting the command-line application.
 * @author Robert McGarvey
 * @version 29 Nov 2026 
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

            // Initialise student programme registrations
            RegistrationManager registrations = new RegistrationManager(
                    new RegistrationCsvRepository(Path.of("data", "registrations.csv")), students, programmes);
            // Initialise programme module links and faculty assignments
            AcademicLinks links = new AcademicLinks(
                    new ProgrammeModuleCsvRepository(Path.of("data", "programme_modules.csv")),
                    new FacultyModuleCsvRepository(Path.of("data", "faculty_modules.csv")), programmes, modules);
            // Load module results after registrations and curriculum have been loaded
            ResultManager results = new ResultManager(
                    new ResultCsvRepository(Path.of("data", "results.csv")), registrations, modules, links);
            // Initialise the academic calculation and review services
            QcaCalculator qca = new QcaCalculator();
            TranscriptService transcripts = new TranscriptService(qca);
            AcademicReviewService reviews = new AcademicReviewService(students, programmes, registrations,
                    links, results, qca, new BoardDecisionCsvRepository(Path.of("data", "board_decisions.csv")));

            // Start the console application and close the scanner on exit        
            try (Scanner scanner = new Scanner(System.in)) {
                new ConsoleApp(students, accounts, programmes, modules, registrations, links, results, transcripts, reviews, qca, scanner).run();
            }
        } catch (IOException | IllegalArgumentException e) {
            // Handle errors when accessing CSV files
            System.out.println("Could not read or save CSV data: " + e.getMessage());
        }
    }
}
