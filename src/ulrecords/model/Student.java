
package ulrecords.model;

/**
 * Represents an individual student within the student records system.
 * Stores the student's ID, name and university email address.
 * @author Robert McGarvey
 * @version 23 Nov 2026
 */

public class Student {

    // Student id number
    private String studentId;

    // Students personal information
    private String firstName;
    private String lastName;

    // Students university email address
    private String email;

    /**
     * Creates a new student object using the supplied details.
     * @param id student identification number
     * @param first student's first name
     * @param last student's last name
     * @param emailAddress student's email address
     */
    public Student(String id, String first, String last, String emailAddress) {
        studentId = id;
        firstName = first;
        lastName = last;
        email = emailAddress;
    }

    /** @return students id number */
    public String getStudentId() {
        return studentId;
    }

    /**
     * Combines the student's first and last names.
     * @return students full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** @return students university email address */
    public String getEmail() {
        return email;
    }

    /** @return students first name */
    public String getFirstName() {
        return firstName;
    }

    /** @return students last name */
    public String getLastName() {
        return lastName;
    }

    /**
     * Displays the students ID, full name and email
     * in a single line within the console.
     */
    public void printDetails() {
        System.out.println(studentId + " | " + getFullName() + " | " + email);
    }
}
