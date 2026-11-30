package ulrecords.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.Programme;

/**
 * Represents a university programme in the records system.
 * @author Alex Daly
 * @version 27 Nov 2026
 */

public class ProgrammeCsvRepository {

    private static final String HEADER =
        "programmeCode,programmeName,level,durationYears,programmeType,department";

    private final Path file;

    public ProgrammeCsvRepository(Path file) {
        this.file = file;
    }

    public List<Programme> load() throws IOException {

        List<Programme> programmes = new ArrayList<>();

        if (!Files.exists(file)) {
            return programmes;
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        if (lines.isEmpty()) {
            return programmes;
        }

        if (!lines.get(0).equals(HEADER)) {
            throw new IOException("Invalid CSV header " + file);
        }

        for (int i = 1; i < lines.size(); i++) {

            if (lines.get(i).isBlank()) {
                continue;
            }

            String[] columns = lines.get(i).split(",");

            if (columns.length != 6) {
                throw new IOException("6 columns expected on line " + (i + 1));
            }

            programmes.add(new Programme(
                columns[0],
                columns[1],
                columns[2],
                Integer.parseInt(columns[3]),
                columns[4],
                columns[5]
            ));
        }

        return programmes;
    }

    public void save(List<Programme> programmes) throws IOException {

        Files.createDirectories(file.getParent());

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (Programme programme : programmes) {
            lines.add(
                programme.getProgrammeCode() + "," +
                programme.getProgrammeName() + "," +
                programme.getLevel() + "," +
                programme.getDurationYears() + "," +
                programme.getProgrammeType() + "," +
                programme.getDepartment()
            );
        }

        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}