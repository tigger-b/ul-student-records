package ulrecords.manager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.Programme;
import ulrecords.model.Registration;
import ulrecords.repository.RegistrationCsvRepository;

/**
 * Manages student registrations and ensures that students
 * and programmes exist before creating a registration.
 * Allows one registration per student per academic year.
 * @author Robert McGarvey
 * @version 29 Nov 2026
 */

public class RegistrationManager {
    private final RegistrationCsvRepository repository;
    private final StudentManager students;
    private final ProgrammeManager programmes;
    private final List<Registration> registrations;

    public RegistrationManager(RegistrationCsvRepository repository, StudentManager students,
                               ProgrammeManager programmes) throws IOException {
        this.repository = repository;
        this.students = students;
        this.programmes = programmes;
        registrations = new ArrayList<>();
        for (Registration registration : repository.load()) { // Load and validate previously saved registrations
            validate(registration);
            if (findRegistration(registration.getStudentId(), registration.getAcademicYear()) != null) { // Prevent duplicate registrations for the same academic year
                throw new IllegalArgumentException("Duplicate yearly registration.");
            }
            registrations.add(registration);
        }
    }

    /** returnsa copy of the list of registrations */
    public List<Registration> getRegistrations() { return new ArrayList<>(registrations); }

    /** Searches for a student's registration in a particular academic year. */
    public final Registration findRegistration(String studentId, int year) {
        for (Registration registration : registrations) {
            if (registration.getStudentId().equals(studentId) && registration.getAcademicYear() == year)
                return registration;
        }
        return null;
    }

    /** 	Validates and saves a new student registration.*/
    public void register(String studentId, String programmeCode, int year, int stage) throws IOException {
        Programme programme = programmes.findProgramme(programmeCode);
        if (programme == null) throw new IllegalArgumentException("Programme not found.");

        // Use the programme code stored in the programme manager
        Registration registration = new Registration(studentId, programme.getProgrammeCode(), year, stage); 
        validate(registration);
        if (findRegistration(studentId, year) != null)
            throw new IllegalArgumentException("Student already registered for this academic year.");

        // Save the updated list before changing the list stored in memory
        List<Registration> updated = new ArrayList<>(registrations);
        updated.add(registration);
        repository.save(updated);
        registrations.add(registration);
    }

    /**	Checks that the student, programme and year of study are valid. */
    private void validate(Registration registration) {
        if (students.findStudent(registration.getStudentId()) == null)
            throw new IllegalArgumentException("Student not found: " + registration.getStudentId());
        Programme programme = programmes.findProgramme(registration.getProgrammeCode());
        if (programme == null) throw new IllegalArgumentException("Programme not found.");
        
        // Ensure the year of study is within the duration of the programme
        if (registration.getAcademicYear() < 1900 || registration.getAcademicYear() > 9999
                || registration.getYearOfStudy() < 1 || registration.getYearOfStudy() > programme.getDurationYears())
            throw new IllegalArgumentException("Invalid academic year or year of study.");
    }
}
