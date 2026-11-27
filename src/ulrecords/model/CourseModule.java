package ulrecords.model;

public class CourseModule {

    private String moduleCode;
    private String moduleName;
    private int credits;
    private String semester;

    public CourseModule(String moduleCode, String moduleName, int credits, String semester) {
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.credits = credits;
        this.semester = semester;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public String getModuleName() {
        return moduleName;
    }

    public int getCredits() {
        return credits;
    }

    public String getSemester() {
        return semester;
    }
}