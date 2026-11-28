package ulrecords.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.manager.StudentManager;
import ulrecords.model.UserAccount;
import ulrecords.model.UserRole;
import ulrecords.repository.UserAccountCsvRepository;

/**
 * User account authentication
 * 
 * Handles user logins, account management and access permissions.
 * Account information is loaded from and saved to a CSV file.
 * 
 * If no accounts in csv folder or csv folder missing, Makes a demo admin account
 *      Name: admin
 *      Pass: admin123
 * 
 * @author Robert McGarvey
 * @version 23 Nov 2026
 */


/** Basic CSV-backed logins and account management for the coursework demo. */
public class AuthenticationService {
    private final UserAccountCsvRepository repository;  // Used to load and save account information
    private final StudentManager students;              // Used to check existing student records
    private final List<UserAccount> accounts;           // List of accounts currently stored in memory

    // Loads existing accounts and creates a default administrator if no accounts exist.
    public AuthenticationService(UserAccountCsvRepository repository, StudentManager students)
            throws IOException {
        this.repository = repository;
        this.students = students;
        this.accounts = new ArrayList<>(repository.load());
       
        // Create a default admin if no accounts exist
        if (accounts.isEmpty()) {
            accounts.add(new UserAccount("admin", "admin123", UserRole.ADMIN, ""));
            repository.save(accounts);
            System.out.println("Demo administrator created: admin / admin123");
        }
    }

    /** Checks the entered username and password against existing accounts.
     * 
     * @param username username entered by the user
     * @param password password entered by the user
     * @return matching user account or null if login fails 
     */
    public UserAccount login(String username, String password) {
        for (UserAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username)
                    && account.getPassword().equals(password)) {
                return account;
            }
        }
        return null;
    }

    // Returns a copy of the account list. Restricted to admin.
    public List<UserAccount> getAccounts(UserAccount user) {
        requireAdmin(user);
        return new ArrayList<>(accounts);
    }

    // Creates a new user account after validating the entered details.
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

        // Ensure the username is not already in use
        if (findAccount(username) != null) {
            throw new IllegalArgumentException("That username is already in use.");
        }

        // Student accounts must be linked to an existing student record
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
            accounts.remove(accounts.size() - 1); // Remove the newly added account if saving fails
            throw e;
        }
    }

    // Updates a users password and saves the changes to CSV.
    public void changePassword(UserAccount user, String username, String newPassword)
            throws IOException {

        // Admins can change any password.
        // Other users can only change their own.
        if (!isKnownAccount(user) || (user.getRole() != UserRole.ADMIN
                && !user.getUsername().equalsIgnoreCase(username))) {
            throw new IllegalArgumentException("You can only change your own password.");
        }
        checkCsvField(newPassword);
        if (newPassword.isBlank()) throw new IllegalArgumentException("Password cannot be empty.");
        UserAccount target = findAccount(username);
        if (target == null) throw new IllegalArgumentException("Account not found.");
        String oldPassword = target.getPassword(); // Store the old password in case saving fails
        target.setPassword(newPassword);
        try {
            repository.save(accounts);
        } catch (IOException e) {
            target.setPassword(oldPassword); // Restore the previous password if saving
            throw e;
        }
    }

    // Students can only view their own records.
    // Other account roles can view any student record.
    public boolean canViewStudent(UserAccount user, String studentId) {
        return isKnownAccount(user) && (user.getRole() != UserRole.STUDENT
                || user.getStudentId().equals(studentId));
    }

    // Searches for an account using its username.
    private UserAccount findAccount(String username) {
        for (UserAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username)) return account;
        }
        return null;
    }

    // Checks that the current user has admin perms.
    private void requireAdmin(UserAccount user) {
        if (!isKnownAccount(user) || user.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Administrator access required.");
        }
    }

    // Checks that the searched account is an existing account held in memory.
    private boolean isKnownAccount(UserAccount user) {
        return user != null && findAccount(user.getUsername()) == user;
    }

    // Prevents characters that would interfere with the CSV file.
    private static void checkCsvField(String value) {
        if (value == null || value.contains(",") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException("Fields cannot contain commas or new lines.");
        }
    }
}
