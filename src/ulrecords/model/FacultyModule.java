package ulrecords.model;

/**
 * Links a faculty account to a module.
 * Used to determine which modules a faculty member
 * is allowed to submit results for.
 *
 * @author Robert McGarvey
 * @version 29 Nov 2026
 */

/** Links a faculty account to a module it is allowed to grade. */
public class FacultyModule {
    private final String username;
    private final String moduleCode;

    /**
     * Creates a faculty module assignment.
     *
     * @param username username of the faculty member
     * @param moduleCode module assigned to the faculty member
     */
    public FacultyModule(String username, String moduleCode) {
        this.username = username;
        this.moduleCode = moduleCode;
    }
    public String getUsername() { return username; }
    public String getModuleCode() { return moduleCode; }
}
