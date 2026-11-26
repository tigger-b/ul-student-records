package ulrecords.repository;

import ulrecords.model.UserAccount;
import ulrecords.model.UserRole;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the four-column accounts CSV file. */
public class UserAccountCsvRepository {
    private static final String HEADER = "username,password,role,studentId";
    private final Path path;

    public UserAccountCsvRepository(Path path) {
        this.path = path;
    }

    public List<UserAccount> load() throws IOException {
        List<UserAccount> accounts = new ArrayList<>();
        if (!Files.exists(path)) return accounts;

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
            throw new IOException("Invalid accounts.csv header. Expected: " + HEADER
                    + ". If you used the previous hashed-password version, back up that file first.");
        }
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            String[] values = lines.get(i).split(",", -1);
            if (values.length != 4) {
                throw new IOException("Invalid account row at line " + (i + 1));
            }
            try {
                accounts.add(new UserAccount(values[0], values[1],
                        UserRole.valueOf(values[2]), values[3]));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid role at line " + (i + 1), e);
            }
        }
        return accounts;
    }

    public void save(List<UserAccount> accounts) throws IOException {
        if (path.toAbsolutePath().getParent() != null) {
            Files.createDirectories(path.toAbsolutePath().getParent());
        }
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (UserAccount account : accounts) {
            lines.add(account.getUsername() + "," + account.getPassword() + ","
                    + account.getRole() + "," + account.getStudentId());
        }
        Files.write(path, lines, StandardCharsets.UTF_8);
    }
}
