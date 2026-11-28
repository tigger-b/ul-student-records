package ulrecords.model;

/**
 * Represents a user account within the student records system.
 * Stores login details, account role and any linked student ID.
 * Passwords are stored as plain text for this coursework demonstration.
 * @author Robert McGarvey
 * @version 23 Nov 2026
 */
public class UserAccount {

    // Account login details
    private final String username;
    private String password;

    // users access permissions
    private final UserRole role;

    // Lins the acc to a student record
    private final String studentId;

    /**
     * Creates a new user account.
     * @param username username used to log in
     * @param password account password
     * @param role type of user account
     * @param studentId linked student ID, empty for non-student accounts
     */
    public UserAccount(String username, String password, UserRole role, String studentId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.studentId = studentId;
    }

    /** @return account username */
    public String getUsername() { return username; }

    /** @return current account password */
    public String getPassword() { return password; }

    /** @return role assigned to the account */
    public UserRole getRole() { return role; }

    /** @return linked student ID */
    public String getStudentId() { return studentId; }

    /**
     * Updates the account password.
     * @param password new account password
     */
    public void setPassword(String password) { this.password = password; }
}
