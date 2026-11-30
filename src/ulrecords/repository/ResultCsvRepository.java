package ulrecords.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.Grade;
import ulrecords.model.ModuleResult;


/**
 * Handles loading and saving student module results.
 * @author Robert McGarvey
 * @version 29 Nov 2026
 */


/**
 * Loads previously recorded module results from the CSV file.
 *
 * @return list of saved module results
 * @throws IOException if the file cannot be read or contains invalid data
 */
public class ResultCsvRepository {
    private static final String HEADER = "studentId,moduleCode,credits,grade,semester";
    private final Path file;

    public ResultCsvRepository(Path file) { this.file = file; }

    /** Loads existing records, reporting invalid numeric or enum fields. */
    public List<ModuleResult> load() throws IOException {
        List<ModuleResult> records = new ArrayList<>();
        // Convert each CSV row into a ModuleResult object
        for (String[] row : CsvTable.read(file, HEADER)) {
            try {
                // Convert the stored grade into its corresponding Grade enum
                records.add(new ModuleResult(row[0], row[1], Integer.parseInt(row[2]), Grade.valueOf(row[3]), row[4]));
            } catch (IllegalArgumentException e) {
                // Report invalid numeric values or grades in the CSV file
                throw new IOException("Invalid record in " + file + ": " + String.join(",", row), e);
            }
        }
        return records;
    }

    /**
     * Saves the current list of module results to the CSV file.
     * Overwrites the previously stored results.
     *
     * @param records list of results to be saved
     * @throws IOException if the file cannot be written
     */
    public void save(List<ModuleResult> records) throws IOException {
        // Convert each result into a row for the CSV file
        List<String[]> rows = new ArrayList<>();
        for (ModuleResult record : records) {
            rows.add(new String[] {
                record.getStudentId(),
                record.getModuleCode(),
                String.valueOf(record.getCredits()),
                record.getGrade().name(),
                record.getSemester()
            });
        }
        // Pass the rows to CsvTable to write to the file
        CsvTable.write(file, HEADER, rows);
    }
}
