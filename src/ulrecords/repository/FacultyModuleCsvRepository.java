package ulrecords.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.FacultyModule;

/**
 * Handles loading and saving faculty module assignments.
 * @author Robert McGarvey
 * @version 29 Nov 2026 
 */

/** Loads and saves faculty module assignments using CSV. */
public class FacultyModuleCsvRepository {
    private static final String HEADER = "username,moduleCode";
    private final Path file;

    public FacultyModuleCsvRepository(Path file) { this.file = file; }

    /** Loads faculty assignments from the CSV file. */
    public List<FacultyModule> load() throws IOException {
        List<FacultyModule> records = new ArrayList<>();
        for (String[] row : CsvTable.read(file, HEADER)) {
            records.add(new FacultyModule(row[0], row[1]));
        }
        return records;
    }

    /** Saves the current list of records. */
    public void save(List<FacultyModule> records) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (FacultyModule record : records) {
            rows.add(new String[] {
                record.getUsername(),
                record.getModuleCode()
            });
        }
        CsvTable.write(file, HEADER, rows);
    }
}
