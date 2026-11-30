package ulrecords.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.BoardDecision;
import ulrecords.model.ProgressionStatus;

/**
 * Handles loading and saving examination board decisions.
 * @author Robert McGarvey
 * @version 29 Nov 2026 
 */

public class BoardDecisionCsvRepository {
    private static final String HEADER = "studentId,programmeCode,academicYear,qca,status,award";
    private final Path file;

    public BoardDecisionCsvRepository(Path file) { this.file = file; }

    /** Loads existing records, reporting invalid numeric or enum fields. */
    public List<BoardDecision> load() throws IOException {
        List<BoardDecision> records = new ArrayList<>();
        for (String[] row : CsvTable.read(file, HEADER)) {
            try {
                records.add(new BoardDecision(row[0], row[1], Integer.parseInt(row[2]), Double.parseDouble(row[3]), ProgressionStatus.valueOf(row[4]), row[5]));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid record in " + file + ": " + String.join(",", row), e);
            }
        }
        return records;
    }

    /** Saves the current list of records. */
    public void save(List<BoardDecision> records) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (BoardDecision record : records) {
            rows.add(new String[] {
                record.getStudentId(),
                record.getProgrammeCode(),
                String.valueOf(record.getAcademicYear()),
                String.valueOf(record.getQca()),
                record.getStatus().name(),
                record.getAward()
            });
        }
        CsvTable.write(file, HEADER, rows);
    }
}
