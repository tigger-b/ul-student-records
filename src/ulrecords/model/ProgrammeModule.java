package ulrecords.model;

/**
 * Links a module to a particular programme, year of study
 * and semester.
 * Allows the same module to be used across multiple programmes.
 * @author Robert McGarvey
 * @version 29 Nov 2026
 */


/** Identifies a module on a particular programme and year of study. */
public class ProgrammeModule {
    private final String programmeCode;
    private final String moduleCode;
    private final int yearOfStudy; // Stage of the programme
    private final String semester; // AUT or SPR

    /**
     * Creates a link between a programme and a module.
     * @param programmeCode programme the module belongs to
     * @param moduleCode module being linked
     * @param yearOfStudy year in which the module is taken
     * @param semester semester in which the module is taken
     */
    public ProgrammeModule(String programmeCode, String moduleCode, int yearOfStudy, String semester) {
        this.programmeCode = programmeCode;
        this.moduleCode = moduleCode;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
    }
    public String getProgrammeCode() { return programmeCode; }
    public String getModuleCode() { return moduleCode; }
    public int getYearOfStudy() { return yearOfStudy; }
    public String getSemester() { return semester; }
}
