package ulrecords.model;

/**
 * Stores a student's registration for a particular academic year.
 * Links the student to a programme and year of study.
 * @author Robert McGarvey
 * @version 29 Nov 2026
 */

/** Links a student to a programme and stage for one academic year. */
public class Registration {
    private final String studentId;     // Registered student's ID
    private final String programmeCode; // Programme the student is registered on
    private final int academicYear;     // Starting year of the academic year
    private final int yearOfStudy;      // Current stage of the programme

    /**
     * Creates a registration for a student.
     * @param studentId ID of the student
     * @param programmeCode code of the selected programme
     * @param academicYear starting year, e.g. 2026 for 2026/27
     * @param yearOfStudy year of the programme the student is entering
     */
    public Registration(String studentId, String programmeCode, int academicYear, int yearOfStudy) {
        this.studentId = studentId;
        this.programmeCode = programmeCode;
        this.academicYear = academicYear;
        this.yearOfStudy = yearOfStudy;
    }
    public String getStudentId() { return studentId; }
    public String getProgrammeCode() { return programmeCode; }
    public int getAcademicYear() { return academicYear; }
    public int getYearOfStudy() { return yearOfStudy; }
}
