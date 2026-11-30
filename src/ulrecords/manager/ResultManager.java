package ulrecords.manager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.CourseModule;
import ulrecords.model.Grade;
import ulrecords.model.ModuleResult;
import ulrecords.model.ProgrammeModule;
import ulrecords.model.Registration;
import ulrecords.model.UserAccount;
import ulrecords.repository.ResultCsvRepository;


/**
 * Manages student module results.
 * Handles recording and updating grades, checking registrations
 * and ensuring faculty members have permission to submit results.
 * @author Robert McGarvey
 * @version 29 Nov 2026
 */

public class ResultManager {
    private final ResultCsvRepository repository;
    private final RegistrationManager registrations;
    private final ModuleManager modules;
    private final AcademicLinks links;
    private final List<ModuleResult> results;

    public ResultManager(ResultCsvRepository repository, RegistrationManager registrations,
                         ModuleManager modules, AcademicLinks links) throws IOException {
        this.repository = repository;
        this.registrations = registrations;
        this.modules = modules;
        this.links = links;
        results = new ArrayList<>();
        for (ModuleResult result : repository.load()) {
            validate(result.getStudentId(), result.getModuleCode(), result.getSemester());
            // Check previously saved results before loading them into memory
            if (result.getCredits() <= 0 || result.getGrade() == null) {
                throw new IllegalArgumentException("Invalid saved result.");
            }
            // Prevent multiple results for the same student, module and semester
            if (findResultIndex(result.getStudentId(), result.getModuleCode(), result.getSemester()) != -1) {
                throw new IllegalArgumentException("Duplicate saved result.");
            }
            results.add(result);
        }
    }

    /** Returns results belonging to the specified student only. */
    public List<ModuleResult> getResultsForStudent(String studentId) {
        List<ModuleResult> studentResults = new ArrayList<>();
        for (ModuleResult result : results) {
            if (result.getStudentId().equals(studentId)) studentResults.add(copy(result));
        }
        return studentResults;
    }

    public ModuleResult findResult(String studentId, String moduleCode, String semester) {
        int index = findResultIndex(studentId, moduleCode, semester);
        return index == -1 ? null : copy(results.get(index));
    }

    /** Records a new grade or updates an existing grade for the same semester. */
    public void recordResult(UserAccount user, String studentId, String moduleCode, String semester,
                             Grade grade, boolean update) throws IOException {
        CourseModule module = validate(studentId, moduleCode, semester);
        // Check that the faculty member is assigned to the module
        if (!links.isAssigned(user, module.getModuleCode())) throw new IllegalArgumentException("You are not assigned to this module.");

        // Makes sure a grade is provided
        if (grade == null) throw new IllegalArgumentException("Grade required.");

        // Check whether a result already exists
        int index = findResultIndex(studentId, module.getModuleCode(), semester);
        if (index != -1 && !update) throw new IllegalArgumentException("Result already exists. Use Update result.");
        if (index == -1 && update) throw new IllegalArgumentException("Result not found.");

        List<ModuleResult> updated = new ArrayList<>(results);
        if (update) {
            // Change a copy so the original grade stays intact if saving fails.
            ModuleResult result = copy(results.get(index));
            result.setGrade(grade);
            updated.set(index, result);
        } else {
            // Use the credits from the module catalogue rather than user input
            updated.add(new ModuleResult(studentId, module.getModuleCode(), module.getCredits(), grade, semester));
        }
        repository.save(updated);
        results.clear();
        results.addAll(updated);
    }

    private CourseModule validate(String studentId, String moduleCode, String semester) {
        if (semester == null || !semester.matches("[0-9]{4}-(AUT|SPR)"))
            throw new IllegalArgumentException("Semester must be YYYY-AUT or YYYY-SPR.");
        CourseModule module = modules.findModule(moduleCode);
        // Extract the academic starting year from the semester
        Registration registration = registrations.findRegistration(studentId, Integer.parseInt(semester.substring(0, 4)));
        if (module == null || module.getCredits() <= 0 || registration == null)
            throw new IllegalArgumentException("Valid module and yearly student registration required.");
        // Check that the module is part of the student's registered programme stage
        for (ProgrammeModule link : links.getExpectedModules(registration)) {
            if (link.getModuleCode().equalsIgnoreCase(moduleCode) && semester.endsWith(link.getSemester())) return module;
        }
        throw new IllegalArgumentException("Module is not on the student's programme stage and semester.");
    }

    // Returns the position of an existing result, or -1 if it is not found.
    private int findResultIndex(String studentId, String moduleCode, String semester) {
        for (int i = 0; i < results.size(); i++) {
            ModuleResult result = results.get(i);
            if (result.getStudentId().equals(studentId)
                    && result.getModuleCode().equalsIgnoreCase(moduleCode)
                    && result.getSemester().equals(semester)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Creates a copy of a module result to prevent the original
     * grade from being changed outside the result manager.
     * @param result module result to be copied
     * @return copy of the module result
     */
    private ModuleResult copy(ModuleResult result) {
        return new ModuleResult(result.getStudentId(), result.getModuleCode(), result.getCredits(),
                result.getGrade(), result.getSemester());
    }
}
