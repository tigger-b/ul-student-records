package ulrecords.model;

/**
 * Represents a course module in the university records system.
 * @author Alex Daly
 * @version 27 Nov 2026
 */

public class CourseModule {

    private String moduleCode; // Unique identifier for the module
    private String moduleName; // Name of the module
    private int credits; // Number of credits for the module
    private String semester; // Semester in which the module is offered
    
    /**
     * Creates a module with its identifying details.
     *
     * @param moduleCode the unique module code
     * @param moduleName the module's name
     * @param credits the number of credits awarded
     * @param semester the semester in which the module is offered
     */
    public CourseModule(String moduleCode, String moduleName, int credits, String semester) {
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.credits = credits;
        this.semester = semester;
    }

    /** @return the module code */
    public String getModuleCode() {
        return moduleCode;
    }

    /** @return the module name */
    public String getModuleName() {
        return moduleName;
    }

    /** @return the number of credits for the module */
    public int getCredits() {
        return credits;
    }

    /** @return the semester in which the module is offered */
    public String getSemester() {
        return semester;
    }
}