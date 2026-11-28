
package ulrecords.manager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.Student;
import ulrecords.repository.StudentCsvRepository;

/**
 * Manages student records within the system.
 * Handles adding students, finding existing students,
 * generating student IDs and validating student details.
 * @author Robert McGarvey
 * @version 23 Nov 2026
 */
public class StudentManager {

    // Used to load and save student records
    private final StudentCsvRepository repository;

    // List of students currently stored in memory
    private final List<Student> students;

    /**
     * Initialises the student manager and loads existing student records.
     * @param repository repository used to access student CSV data
     * @throws IOException if the student records cannot be loaded
     */
    public StudentManager(StudentCsvRepository repository) throws IOException {
        this.repository = repository;
        this.students = new ArrayList<>(repository.load());
    }

    /**
     * Returns a copy of the student list to prevent other classes
     * from directly modifying the original list.
     * @return list of students
     */
    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    /**
     * Searches for an existing student using their ID.
     * @param id student ID to search for
     * @return matching student or null if not found
     */
    public Student findStudent(String id) {
        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(id)) {
                return student;
            }
        }

        return null;
    }

    /**
     * Validates and adds a new student to the system.
     * Saves the updated student list to the CSV file.
     * @param student student to be added
     * @return true if added successfully, false if the ID already exists
     * @throws IOException if the student records cannot be saved
     * @throws IllegalArgumentException if the ID or email is invalid
     */
    public boolean addStudent(Student student) throws IOException {

        // Check that the student ID follows the correct format
        if (!isValidStudentId(student.getStudentId())) {
            throw new IllegalArgumentException("Invalid student ID");
        }

        // Check that the email address matches the student ID
        if (!student.getEmail().equalsIgnoreCase(
                generateStudentEmail(student.getStudentId()))) {
            throw new IllegalArgumentException("Invalid student email");
        }

        // Prevent duplicate student IDs
        if (findStudent(student.getStudentId()) != null) {
            return false;
        }

        students.add(student);

        try {
            repository.save(students);
        } catch (IOException e) {
            // Remove the new student from memory if saving fails
            students.remove(student);
            throw e;
        }

        return true;
    }

    /**
     * Finds the next available student ID using the 2026 year prefix.
     * Starts from the lowest ID to prevent manually entered IDs
     * from disrupting the automatic numbering sequence.
     * @return next available student ID
     * @throws IllegalStateException if all IDs are in use
     */
    public String suggestStudentId() {

        String year = "26"; // Need to move this to some config file 
        int nextNumber = 1;

        while (nextNumber <= 999999) {

            // Format the ID with six digits following the year
            String suggestedId = year + String.format("%06d", nextNumber);

            // Return the ID if it is not already in use
            if (findStudent(suggestedId) == null) {
                return suggestedId;
            }

            // Try the next available number
            nextNumber++;
        }

        throw new IllegalStateException("No student IDs remaining for " + year);
    }

    /**
     * Checks whether a student ID contains exactly eight numeric digits.
     *
     * @param id student ID to be validated
     * @return true if the ID format is valid
     */
    public boolean isValidStudentId(String id) {

        return id != null && id.matches("\\d{8}");
    }

    /**
     * Generates a university email address using the student's ID.
     * @param id student identification number
     * @return generated student email address
     */
    public String generateStudentEmail(String id) {

        return id + "@studentmail.ul.ie";
    }
}
