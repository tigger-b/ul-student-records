package ulrecords.service;

import ulrecords.manager.StudentManager;
import ulrecords.model.UserAccount;
import ulrecords.model.UserRole;
import ulrecords.repository.UserAccountCsvRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Basic CSV-backed logins and account management for the coursework demo. */
public class AuthenticationService {
    private final UserAccountCsvRepository repository;
    private final StudentManager students;
    private final List<UserAccount> accounts;

    public AuthenticationService(UserAccountCsvRepository repository, StudentManager students)
            throws IOException {
        this.repository = repository;
        this.students = students;
        this.accounts = new ArrayList<>(repository.load());
        if (accounts.isEmpty()) {
            accounts.add(new UserAccount("admin", "admin123", UserRole.ADMIN, ""));
            repository.save(accounts);
            System.out.println("Demo administrator created: admin / admin123");
        }
    }

    public UserAccount login(String username, String password) {
        for (UserAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username)
                    && account.getPassword().equals(password)) {
                return account;
            }
        }
        return null;
    }

    public List<UserAccount> getAccounts(UserAccount user) {
        requireAdmin(user);
        return new ArrayList<>(accounts);
    }

    public void addAccount(UserAccount admin, String username, String password,
                           UserRole role, String studentId) throws IOException {
        requireAdmin(admin);
        username = username.trim();
        studentId = studentId.trim();
        checkCsvField(username);
        checkCsvField(password);
        if (username.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        if (role == null) throw new IllegalArgumentException("Select a valid role.");
        if (findAccount(username) != null) {
            throw new IllegalArgumentException("That username is already in use.");
        }
        if (role == UserRole.STUDENT) {
            if (!username.equals(studentId) || students.findStudent(studentId) == null) {
                throw new IllegalArgumentException("Student username must match an existing student ID.");
            }
        } else if (!studentId.isEmpty()) {
            throw new IllegalArgumentException("Only student accounts have a linked student ID.");
        }
        accounts.add(new UserAccount(username, password, role, studentId));
        try {
            repository.save(accounts);
        } catch (IOException e) {
            accounts.remove(accounts.size() - 1);
            throw e;
        }
    }

    public void changePassword(UserAccount user, String username, String newPassword)
            throws IOException {
        if (!isKnownAccount(user) || (user.getRole() != UserRole.ADMIN
                && !user.getUsername().equalsIgnoreCase(username))) {
            throw new IllegalArgumentException("You can only change your own password.");
        }
        checkCsvField(newPassword);
        if (newPassword.isBlank()) throw new IllegalArgumentException("Password cannot be empty.");
        UserAccount target = findAccount(username);
        if (target == null) throw new IllegalArgumentException("Account not found.");
        String oldPassword = target.getPassword();
        target.setPassword(newPassword);
        try {
            repository.save(accounts);
        } catch (IOException e) {
            target.setPassword(oldPassword);
            throw e;
        }
    }

    public boolean canViewStudent(UserAccount user, String studentId) {
        return isKnownAccount(user) && (user.getRole() != UserRole.STUDENT
                || user.getStudentId().equals(studentId));
    }

    private UserAccount findAccount(String username) {
        for (UserAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username)) return account;
        }
        return null;
    }

    private void requireAdmin(UserAccount user) {
        if (!isKnownAccount(user) || user.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Administrator access required.");
        }
    }

    private boolean isKnownAccount(UserAccount user) {
        return user != null && findAccount(user.getUsername()) == user;
    }

    private static void checkCsvField(String value) {
        if (value == null || value.contains(",") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException("Fields cannot contain commas or new lines.");
        }
    }
}
