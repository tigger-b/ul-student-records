
package ulrecords.manager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.Student;
import ulrecords.repository.StudentCsvRepository;

public class StudentManager {

    private final StudentCsvRepository repository;
    private final List<Student> students;

    // Constructor
    public StudentManager(StudentCsvRepository repository) throws IOException {
        this.repository = repository;
        this.students = new ArrayList<>(repository.load());
    }

    // Return a copy of the students list
    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    // Find a student using their ID
    public Student findStudent(String id) {
        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(id)) {
                return student;
            }
        }

        return null;
    }


    // Add a new student and save to CSV
    public boolean addStudent(Student student) throws IOException {

        if (!isValidStudentId(student.getStudentId())) {
            throw new IllegalArgumentException("Invalid student ID");
        }

        if (!student.getEmail().equalsIgnoreCase(
                generateStudentEmail(student.getStudentId()))) {
            throw new IllegalArgumentException("Invalid student email");
        }

        if (findStudent(student.getStudentId()) != null) {
            return false;
        }

        students.add(student);

        try {
            repository.save(students);
        } catch (IOException e) {
            students.remove(student);
            throw e;
        }

        return true;
    }


    // Generate the next available student ID
    public String suggestStudentId() {

        String year = "26";
        int nextNumber = 1;

        while (nextNumber <= 999999) {

            // Generate candidate ID
            String suggestedId = year + String.format("%06d", nextNumber);

            // Check whether the ID already exists
            if (findStudent(suggestedId) == null) {
                return suggestedId;
            }

            // Try the next number
            nextNumber++;
        }

        throw new IllegalStateException("No student IDs remaining for " + year);
    }


    // Check student ID format (8 numeric digits)
    public boolean isValidStudentId(String id) {

        return id != null && id.matches("\\d{8}");
    }

    // Generate email address from student ID
    public String generateStudentEmail(String id) {

        return id + "@studentmail.ul.ie";
    }


}
