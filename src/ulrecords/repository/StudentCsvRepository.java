
package ulrecords.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import ulrecords.model.Student;

public class StudentCsvRepository {

    private static final String HEADER = "studentId,firstName,lastName,email";
    private final Path file;

    public StudentCsvRepository(Path file) {
        this.file = file;
    }

    // Read students from CSV
    public List<Student> load() throws IOException {

        List<Student> students = new ArrayList<>();

        if (!Files.exists(file)) {
            return students;
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        if (lines.isEmpty()) return students;

        if (!lines.get(0).equals(HEADER)) {
            throw new IOException("Unexpected CSV header in " + file);
        }

        for (int i = 1; i < lines.size(); i++) {

            if (lines.get(i).isBlank()) continue;

            List<String> columns;

            try {
                columns = parseRow(lines.get(i));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid CSV on line " + (i + 1), e);
            }

            if (columns.size() != 4) {
                throw new IOException("Expected 4 columns on line " + (i + 1));
            }

            students.add(new Student(
                columns.get(0),
                columns.get(1),
                columns.get(2),
                columns.get(3)
            ));
        }

        return students;
    }

    // Save the current student list to CSV
    public void save(List<Student> students) throws IOException {

        Files.createDirectories(file.getParent());

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (Student student : students) {
            lines.add(
                csv(student.getStudentId()) + "," +
                csv(student.getFirstName()) + "," +
                csv(student.getLastName()) + "," +
                csv(student.getEmail())
            );
        }

        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    // Escape commas and quotes in CSV fields
    private static String csv(String field) {
        String escaped = field.replace("\"", "\"\"");

        return field.contains(",") || field.contains("\"")
                ? "\"" + escaped + "\"" : escaped;
    }

    // Read a CSV row, including quoted fields
    private static List<String> parseRow(String row) {

        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);

            if (c == '"') {
                if (quoted && i + 1 < row.length() && row.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (quoted) {
            throw new IllegalArgumentException("Unclosed quoted field");
        }

        fields.add(current.toString());
        return fields;
    }
}
