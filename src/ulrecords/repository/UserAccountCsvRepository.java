package ulrecords.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.UserAccount;
import ulrecords.model.UserRole;

/**
 * User account csv file managing
 * Handles reading and writing user account information
 * to the accounts CSV file.
 *
 * @author Robert McGarvey
 * @version 23 Nov 2026
 */


/** Reads and writes the four-column accounts CSV file. */
public class UserAccountCsvRepository {

    // Column headings for the accounts CSV file
    private static final String HEADER = "username,password,role,studentId"; 

    // Location of the accounts CSV file
    private final Path path;

    /**
     * Sets the location of the accounts CSV file.
     * @param path location of the CSV file
     */
    public UserAccountCsvRepository(Path path) {
        this.path = path;
    }

    /**
     * Loads existing user accounts from the CSV file.
     * @return list of user accounts
     * @throws IOException if the file cannot be read or is incorrectly formatted
     */
    public List<UserAccount> load() throws IOException {
        List<UserAccount> accounts = new ArrayList<>();

        if (!Files.exists(path)) return accounts; // Return an empty list if the accounts file does not exist

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) { // Check that the CSV file contains the correct column headings
            throw new IOException("Invalid accounts.csv header. Expected: " + HEADER );
        }
        for (int i = 1; i < lines.size(); i++) { // Start at line 1 to skip the CSV header
            if (lines.get(i).isBlank()) continue;
            String[] values = lines.get(i).split(",", -1); // Split the row into fields, keeping any empty fields
            if (values.length != 4) {
                throw new IOException("Invalid account row at line " + (i + 1));
            }
            try { // Create a user account using the information from the CSV row
                accounts.add(new UserAccount(values[0], values[1],
                        UserRole.valueOf(values[2]), values[3]));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid role at line " + (i + 1), e);
            }
        }
        return accounts;
    }

    /**
     * Saves the current list of user accounts to the CSV file.
     * Existing file contents are overwritten.
     * @param accounts list of accounts to be saved
     * @throws IOException if the file cannot be written
     */
    public void save(List<UserAccount> accounts) throws IOException {
        if (path.toAbsolutePath().getParent() != null) { // Create the parent directory if it does not already exist
            Files.createDirectories(path.toAbsolutePath().getParent());
        }
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (UserAccount account : accounts) { // Convert each account into a CSV row
            lines.add(account.getUsername() + "," + account.getPassword() + ","
                    + account.getRole() + "," + account.getStudentId());
        }
        // Write the header and account records to the CSV file
        Files.write(path, lines, StandardCharsets.UTF_8);
    }
}
