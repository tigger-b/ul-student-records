
package ulrecords;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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


    public String generateStudentEmail(String studentId) {
        return studentId + "@studentmail.ul.ie";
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

        String year = "26"; //// Need to add a config file to get the current year and use that instead of hardcoding it
        int highestId = 0;

        for (Student student : students) {

            String id = student.getStudentId();

            // Only check student IDs from 2026
            if (id.matches(year + "\\d{6}")) {

                int number = Integer.parseInt(id.substring(2));

                if (number > highestId) {
                    highestId = number;
                }
            }
        }

        if (highestId >= 999999) {
            throw new IllegalStateException("No student IDs remaining for " + year);
        }

        return year + String.format("%06d", highestId + 1);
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
