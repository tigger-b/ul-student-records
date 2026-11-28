package ulrecords.model;

/**
 * A student's result in one module for one semester.
 * Stores the grade so that QCA, transcripts and progression
 * can be calculated.
 *
 * @author Tadhg Bryant
 * @version 28 Nov 2026
 */

public class ModuleResult {
    /** The ID of the student this result belongs to. */
    private String studentId;
    
    /** The module code, e.g. "CS4013". */
    private String moduleCode;

    /** The number of credits the module is worth. */
    private int credits;

    /** The grade the student achieved. */
    private Grade grade;

    /** The semester the module was taken, e.g. "2026-AUT". */
    private String semester;
    
    /**
     * Creates a module result.
     *
     * @param studentId the student's ID
     * @param moduleCode the module code
     * @param credits the credits the module is worth
     * @param grade the grade achieved
     * @param semester the semester the module was taken
     */
    public ModuleResult(String studentId, String moduleCode, int credits,
                        Grade grade, String semester) {
        this.studentId = studentId;
        this.moduleCode = moduleCode;
        this.credits = credits;
        this.grade = grade;
        this.semester = semester;
    }
    
    /**
     * Gets the student's ID.
     *
     * @return the student's ID
     */
    public String getStudentId() {
        return studentId;
    }
    
    /**
     * Gets the module code.
     *
     * @return the module code
     */
    public String getModuleCode() {
        return moduleCode;
    }
    
    /**
     * Gets the credits the module is worth.
     *
     * @return the number of credits
     */
    public int getCredits() {
        return credits;
    }
    
    /**
     * Gets the grade achieved.
     *
     * @return the grade
     */
    public Grade getGrade() {
        return grade;
    }
    
    /**
     * Gets the semester the module was taken.
     *
     * @return the semester
     */
    public String getSemester() {
        return semester;
    }
    
    /**
     * Updates the grade, e.g. after a repeat exam.
     *
     * @param grade the new grade
     */
    public void setGrade(Grade grade) {
        this.grade = grade;
    }
}
