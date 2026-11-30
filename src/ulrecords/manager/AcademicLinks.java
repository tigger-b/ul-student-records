package ulrecords.manager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.CourseModule;
import ulrecords.model.FacultyModule;
import ulrecords.model.Programme;
import ulrecords.model.ProgrammeModule;
import ulrecords.model.Registration;
import ulrecords.model.UserAccount;
import ulrecords.model.UserRole;
import ulrecords.repository.CsvTable;
import ulrecords.repository.FacultyModuleCsvRepository;
import ulrecords.repository.ProgrammeModuleCsvRepository;
import ulrecords.service.AuthenticationService;

/**
 * Manages the relationships between programmes, modules and faculty accounts.
 * Used to determine which modules a student should take
 * and which faculty members can submit grades.
 * @author Robert McGarvey
 * @version 29 Nov 2026 
 */

public class AcademicLinks {
    // Load and validate the programme curriculum
    // Load existing faculty assignments and check for duplicates
    private final ProgrammeModuleCsvRepository curriculumRepository;
    private final FacultyModuleCsvRepository facultyRepository;
    private final ProgrammeManager programmes;
    private final ModuleManager modules;
    private final List<ProgrammeModule> curriculum;
    private final List<FacultyModule> faculty;

    public AcademicLinks(ProgrammeModuleCsvRepository curriculumRepository,
                         FacultyModuleCsvRepository facultyRepository,
                         ProgrammeManager programmes, ModuleManager modules) throws IOException {
        this.curriculumRepository = curriculumRepository;
        this.facultyRepository = facultyRepository;
        this.programmes = programmes;
        this.modules = modules;
        curriculum = new ArrayList<>();
        for (ProgrammeModule link : curriculumRepository.load()) {
            validateLink(link);
            curriculum.add(link);
        }
        faculty = new ArrayList<>();
        for (FacultyModule link : facultyRepository.load()) {
            if (modules.findModule(link.getModuleCode()) == null) {
                throw new IllegalArgumentException("Unknown faculty module: " + link.getModuleCode());
            }
            if (hasAssignment(link.getUsername(), link.getModuleCode())) {
                throw new IllegalArgumentException("Duplicate faculty assignment.");
            }
            faculty.add(link);
        }
    }

    //*Returns a copy of all programme module links.*/
    public List<ProgrammeModule> getCurriculum() { return new ArrayList<>(curriculum); }
    //* Returns a copy of all faculty module assignments. */
    public List<FacultyModule> getFacultyAssignments() { return new ArrayList<>(faculty); }

    /** Finds the modules associated with a student's programme and year of study. */
    public List<ProgrammeModule> getExpectedModules(Registration registration) {
        // Only include modules matching the programme and year of study
        List<ProgrammeModule> expected = new ArrayList<>();
        for (ProgrammeModule link : curriculum) {
            if (link.getProgrammeCode().equalsIgnoreCase(registration.getProgrammeCode())
                    && link.getYearOfStudy() == registration.getYearOfStudy()) expected.add(link);
        }
        return expected;
    }

    /** Adds an existing module to a programme stage. */
    public void addModule(String programmeCode, String moduleCode, int stage, String semester) throws IOException {
        Programme programme = programmes.findProgramme(programmeCode);
        CourseModule module = modules.findModule(moduleCode);
        if (programme == null || module == null) throw new IllegalArgumentException("Programme or module not found.");
        ProgrammeModule link = new ProgrammeModule(programme.getProgrammeCode(), module.getModuleCode(), stage, semester);
        validateLink(link);
        List<ProgrammeModule> updated = new ArrayList<>(curriculum);
        updated.add(link);
        curriculumRepository.save(updated);
        curriculum.add(link);
    }

    /** Checks that the programme module link is valid and does not already exist. */
    private void validateLink(ProgrammeModule link) {
        Programme programme = programmes.findProgramme(link.getProgrammeCode());
        if (programme == null || modules.findModule(link.getModuleCode()) == null
                || link.getYearOfStudy() < 1 || link.getYearOfStudy() > programme.getDurationYears()
                || !(link.getSemester().equals("AUT") || link.getSemester().equals("SPR")))
            throw new IllegalArgumentException("Invalid programme module link.");
        for (ProgrammeModule old : curriculum) {
            if (old.getProgrammeCode().equalsIgnoreCase(link.getProgrammeCode())
                    && old.getModuleCode().equalsIgnoreCase(link.getModuleCode())
                    && old.getYearOfStudy() == link.getYearOfStudy()
                    && old.getSemester().equals(link.getSemester())) {
                throw new IllegalArgumentException("Module already linked to this stage and semester.");
            }
        }
    }

    /** Assigns an existing faculty account to a module. */
    public void assignFaculty(UserAccount admin, AuthenticationService accounts, String username,
                              String moduleCode) throws IOException {
        // Find an existing account with the faculty role
        UserAccount target = null;
        for (UserAccount account : accounts.getAccounts(admin)) {
            if (account.getUsername().equalsIgnoreCase(username) && account.getRole() == UserRole.FACULTY)
            {
                target = account;
                break;
            }
        }
        CourseModule module = modules.findModule(moduleCode);
        if (target == null || module == null) throw new IllegalArgumentException("Faculty account or module not found.");
        CsvTable.checkField(target.getUsername());
        // Prevent the same faculty member being assigned to a module twice
        if (isAssigned(target, module.getModuleCode())) throw new IllegalArgumentException("Faculty already assigned.");
        FacultyModule link = new FacultyModule(target.getUsername(), module.getModuleCode());
        List<FacultyModule> updated = new ArrayList<>(faculty);
        updated.add(link);
        facultyRepository.save(updated);
        faculty.add(link);
    }

    /** Checks whether a faculty member is assigned to a module. */
    public boolean isAssigned(UserAccount user, String moduleCode) {
        return user != null && user.getRole() == UserRole.FACULTY
                && hasAssignment(user.getUsername(), moduleCode);
    }

    /** 	Searches for an existing faculty module assignment. */
    private boolean hasAssignment(String username, String moduleCode) {
        for (FacultyModule link : faculty) {
            if (link.getUsername().equalsIgnoreCase(username)
                    && link.getModuleCode().equalsIgnoreCase(moduleCode)) return true;
        }
        return false;
    }
}
