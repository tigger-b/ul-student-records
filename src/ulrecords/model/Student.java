
package ulrecords.model;

public class Student {

    // Student information
    private String studentId;
    private String firstName;
    private String lastName;
    private String email;

    // Constructor
    public Student(String id, String first, String last, String emailAddress) {
        studentId = id;
        firstName = first;
        lastName = last;
        email = emailAddress;
    }

    // Methods
    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void printDetails() {
        System.out.println(studentId + " | " + getFullName() + " | " + email);
    }
}
