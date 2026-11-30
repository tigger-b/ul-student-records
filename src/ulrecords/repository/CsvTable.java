package ulrecords.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Contains common methods for reading and writing CSV files.
 * Reduces repeated file handling code across the academic repositories.
 * Uses a simple CSV format without quoted fields.
 * @author Robert McGarvey
 * @version 29 Nov 2026 
 */

/** Shared file handling for the simple, unquoted academic CSV files. */
public class CsvTable {

    /**
     * Checks that a field is suitable for storage in a simple CSV file.
     * Prevents empty fields and characters that could affect the CSV format.
     *
     * @param value field to be checked
     * @throws IllegalArgumentException if the field is invalid
     */
    public static void checkField(String value) {
        if (value == null || value.isBlank() || value.contains(",")
                || value.contains("\n") || value.contains("\r") || value.contains("\"")) {
            throw new IllegalArgumentException("Fields must not be empty or contain commas, quotes or new lines.");
        }
    }

    /**
     * Reads the contents of a CSV file and separates each row
     * into its individual fields.
     *
     * @param file location of the CSV file
     * @param header expected column headings
     * @return list of CSV rows
     * @throws IOException if the file cannot be read or is invalid
     */
    public static List<String[]> read(Path file, String header) throws IOException {
        List<String[]> rows = new ArrayList<>();
        // Return an empty list if the CSV file has not been created yet
        if (!Files.exists(file)) return rows;
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).equals(header)) {
            throw new IOException("Invalid CSV header: " + file);
        }
        // Determine the expected number of columns from the header
        int count = header.split(",").length;
        for (int i = 1; i < lines.size(); i++) {
            // Skip the header and any empty rows
            if (lines.get(i).isBlank()) continue;
            // Keep empty fields so missing values can be detected
            String[] row = lines.get(i).split(",", -1);
            if (row.length != count) throw new IOException("Invalid columns in " + file + " line " + (i + 1));
            try {
                for (String field : row) checkField(field);
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid field in " + file + " line " + (i + 1), e);
            }
            rows.add(row);
        }
        return rows;
    }

    /**
     * Writes the supplied rows to a CSV file.
     * Checks that all rows contain the correct number of valid fields.
     *
     * @param file location of the CSV file
     * @param header column headings
     * @param rows records to be saved
     * @throws IOException if the file cannot be written
     */
    public static void write(Path file, String header, List<String[]> rows) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(header);
        int count = header.split(",").length;
        for (String[] row : rows) {
            if (row.length != count) throw new IllegalArgumentException("Incorrect number of CSV fields.");
            for (String field : row) checkField(field);
            // Join the individual fields into a comma separated row
            lines.add(String.join(",", row));
        }
        // Create the parent directory if required before writing the file
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
