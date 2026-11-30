package ulrecords.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.CourseModule;

/**
 * Represents a course module in the university records system.
 * @author Alex Daly
 * @version 27 Nov 2026
 */

public class ModuleCsvRepository {

    private static final String HEADER =
        "moduleCode,moduleName,credits,semester";

    private final Path file;

    public ModuleCsvRepository(Path file) {
        this.file = file;
    }

    public List<CourseModule> load() throws IOException {

        List<CourseModule> modules = new ArrayList<>();

        if (!Files.exists(file)) {
            return modules;
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        if (lines.isEmpty()) {
            return modules;
        }

        if (!lines.get(0).equals(HEADER)) {
            throw new IOException("Invalid CSV header: " + file);
        }

        for (int i = 1; i < lines.size(); i++) {

            if (lines.get(i).isBlank()) {
                continue;
            }

            String[] columns = lines.get(i).split(",");

            if (columns.length != 4) {
                throw new IOException("4 columns expected on line " + (i + 1));
            }

            modules.add(new CourseModule(
                columns[0],
                columns[1],
                Integer.parseInt(columns[2]),
                columns[3]
            ));
        }

        return modules;
    }

    public void save(List<CourseModule> modules) throws IOException {

        Files.createDirectories(file.getParent());

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (CourseModule module : modules) {
            lines.add(
                module.getModuleCode() + "," +
                module.getModuleName() + "," +
                module.getCredits() + "," +
                module.getSemester()
            );
        }

        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}