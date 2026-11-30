package ulrecords.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.ProgrammeModule;

/**
 * Handles loading and saving the links between programmes and modules.
 * @author Robert McGarvey
 * @version 29 Nov 2026 
 */

/** Loads and saves programme module links using CSV. */
public class ProgrammeModuleCsvRepository {
    private static final String HEADER = "programmeCode,moduleCode,yearOfStudy,semester";
    private final Path file;

    public ProgrammeModuleCsvRepository(Path file) { this.file = file; }

    /** Loads existing records, reporting invalid numeric or enum fields. */
    public List<ProgrammeModule> load() throws IOException {
        List<ProgrammeModule> records = new ArrayList<>();
        for (String[] row : CsvTable.read(file, HEADER)) {
            try {
                records.add(new ProgrammeModule(row[0], row[1], Integer.parseInt(row[2]), row[3]));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid record in " + file + ": " + String.join(",", row), e);
            }
        }
        return records;
    }

    /** Saves the current list of records. */
    public void save(List<ProgrammeModule> records) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (ProgrammeModule record : records) {
            rows.add(new String[] {
                record.getProgrammeCode(),
                record.getModuleCode(),
                String.valueOf(record.getYearOfStudy()),
                record.getSemester()
            });
        }
        CsvTable.write(file, HEADER, rows);
    }
}
