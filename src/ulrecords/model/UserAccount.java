package ulrecords.model;

/** A login account. For this coursework demo, passwords are stored as plain text. */
public class UserAccount {
    private final String username;
    private String password;
    private final UserRole role;
    private final String studentId;

    public UserAccount(String username, String password, UserRole role, String studentId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.studentId = studentId;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }
    public String getStudentId() { return studentId; }
    public void setPassword(String password) { this.password = password; }
}
