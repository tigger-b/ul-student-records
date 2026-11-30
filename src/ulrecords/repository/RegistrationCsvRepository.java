package ulrecords.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.Registration;

/**
 * Handles loading and saving student programme registrations.
 * @author Robert McGarvey
 * @version 29 Nov 2026
 */

/** Loads and saves registration records using CSV. */
public class RegistrationCsvRepository {
    private static final String HEADER = "studentId,programmeCode,academicYear,yearOfStudy";
    private final Path file;

    public RegistrationCsvRepository(Path file) { this.file = file; }

    /**
     * Loads previously recorded module results from the CSV file.
     * @return list of saved registrations
     * @throws IOException if the file cannot be read or contains invalid data
     */
    public List<Registration> load() throws IOException {
        // Convert each CSV row into a ModuleResult object
        List<Registration> records = new ArrayList<>();
        for (String[] row : CsvTable.read(file, HEADER)) {
            try {
                records.add(new Registration(row[0], row[1], Integer.parseInt(row[2]), Integer.parseInt(row[3])));
            } catch (IllegalArgumentException e) {
                // Report any invalid numeric values in the CSV file
                throw new IOException("Invalid record in " + file + ": " + String.join(",", row), e);
            }
        }
        return records;
    }

    /**
     * Saves the current list of module results to the CSV file.
     * Overwrites the previously stored results.
     * @param records list of registrations to be saved
     * @throws IOException if the file cannot be written
     */
    public void save(List<Registration> records) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (Registration record : records) {
            rows.add(new String[] {
                record.getStudentId(),
                record.getProgrammeCode(),
                String.valueOf(record.getAcademicYear()),
                String.valueOf(record.getYearOfStudy())
            });
        }
        CsvTable.write(file, HEADER, rows);
    }
}
