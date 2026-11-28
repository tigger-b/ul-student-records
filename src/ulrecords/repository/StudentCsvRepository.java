
package ulrecords.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.Student;

/**
 * Handles loading and saving student records using a CSV file.
 * Converts CSV records into Student objects and vice versa.
 * @author Robert McGarvey
 * @version 23 Nov 2026
 */

public class StudentCsvRepository {

    private static final String HEADER = "studentId,firstName,lastName,email"; // Column headings for the student CSV file
    private final Path file; // Location of the student CSV file

    /**
     * Sets the location of the student CSV file.
     * @param file location of the CSV file
     */
    public StudentCsvRepository(Path file) {
        this.file = file;
    }

    /**
     * Loads existing student records from the CSV file.
     * @return list of students stored in the file
     * @throws IOException if the file cannot be read or is incorrectly formatted
     */
    public List<Student> load() throws IOException {

        List<Student> students = new ArrayList<>();

        // Return an empty list if no student file exists
        if (!Files.exists(file)) {
            return students;
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        if (lines.isEmpty()) return students;

        // Check that the CSV file has the expected column headings
        if (!lines.get(0).equals(HEADER)) {
            throw new IOException("Unexpected CSV header in " + file);
        }

        // Loop through the student records, skipping the header
        for (int i = 1; i < lines.size(); i++) {

            if (lines.get(i).isBlank()) continue; // Ignore empty rows

            List<String> columns;

            // Separate the CSV row into individual fields
            try {
                columns = parseRow(lines.get(i));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid CSV on line " + (i + 1), e);
            }

            // Check all 4 student fields are present
            if (columns.size() != 4) {
                throw new IOException("Expected 4 columns on line " + (i + 1));
            }

            // Create a student object from the CSV record
            students.add(new Student(
                columns.get(0),
                columns.get(1),
                columns.get(2),
                columns.get(3)
            ));
        }

        return students;
    }

    /**
     * Saves the current list of students to the CSV file,
     * overwriting the existing records.
     * @param students list of students to be saved
     * @throws IOException if the file cannot be written
     */
    public void save(List<Student> students) throws IOException {

        // Create the data directory if it does not exist, oh why do you not exist.....
        Files.createDirectories(file.getParent());

        // Add the CSV header before adding student records
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        // Convert each student object into a CSV row
        for (Student student : students) {
            lines.add(
                csv(student.getStudentId()) + "," +
                csv(student.getFirstName()) + "," +
                csv(student.getLastName()) + "," +
                csv(student.getEmail())
            );
        }

        // Write all student records to the CSV file
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /**
     * Formats a field for storage in a CSV file.
     * Handles fields containing commas or quotation marks.
     * This is for surnames with commas or quotation marks such as O'Neil or if someone has a double name (or just being annoying)
     * It will prevent it from being interperated as 2 seperate columns
     * @param field value to be formatted
     * @return CSV formatted value
     */
    private static String csv(String field) {
        // Escape existing quotation marks by doubling them
        String escaped = field.replace("\"", "\"\"");

        // Surround fields containing commas or quotes with quotation marks
        return field.contains(",") || field.contains("\"")
                ? "\"" + escaped + "\"" : escaped;
    }

    /**
     * Separates a CSV row into individual fields while
     * accounting for commas and quotation marks within fields.
     * @param row CSV row to be separated
     * @return list of fields from the row
     * @throws IllegalArgumentException if a quoted field is not closed
     */
    private static List<String> parseRow(String row) {

        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder(); // Stores the contents of the current field
        boolean quoted = false; // Tracks whether we are currently inside a quoted field

        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);

            // Two consecutive quotes represent a literal quotation mark
            if (c == '"') {
                if (quoted && i + 1 < row.length() && row.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    // Enter or leave a quoted field
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                // Commas outside quoted fields separate columns
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        // Check that all quoted fields have been closed
        if (quoted) {
            throw new IllegalArgumentException("Unclosed quoted field");
        }

        // Add the final field as there is no comma after it
        fields.add(current.toString());
        return fields;
    }
}
