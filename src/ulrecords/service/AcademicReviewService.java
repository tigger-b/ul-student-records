package ulrecords.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.manager.AcademicLinks;
import ulrecords.manager.ProgrammeManager;
import ulrecords.manager.RegistrationManager;
import ulrecords.manager.ResultManager;
import ulrecords.manager.StudentManager;
import ulrecords.model.AwardClassification;
import ulrecords.model.BoardDecision;
import ulrecords.model.ModuleResult;
import ulrecords.model.Programme;
import ulrecords.model.ProgrammeModule;
import ulrecords.model.ProgressionStatus;
import ulrecords.model.Registration;
import ulrecords.model.Student;
import ulrecords.repository.BoardDecisionCsvRepository;

/**
 * Connects student registrations and results to the existing
 * academic calculation services.
 * Handles annual QCA, progression checks, award eligibility
 * and the saving of examination board decisions.
 * @author Robert McGarvey
 * @version 29 Nov 2026 
 */


/** Connects the existing progression and exam board services to stored records. */
public class AcademicReviewService {
    private final StudentManager students;
    private final ProgrammeManager programmes;
    private final RegistrationManager registrations;
    private final AcademicLinks links;
    private final ResultManager results;
    private final QcaCalculator qca;
    private final ProgressionService progression;
    private final ExamBoardService board;
    private final BoardDecisionCsvRepository repository;
    private final List<BoardDecision> decisions;

    public AcademicReviewService(StudentManager students, ProgrammeManager programmes,
                                 RegistrationManager registrations, AcademicLinks links,
                                 ResultManager results, QcaCalculator qca,
                                 BoardDecisionCsvRepository repository) throws IOException {
        this.students = students;
        this.programmes = programmes;
        this.registrations = registrations;
        this.links = links;
        this.results = results;
        this.qca = qca;
        // Initialise the existing academic services using the same QCA calculator
        progression = new ProgressionService(qca);
        board = new ExamBoardService(progression, qca);
        this.repository = repository;
        // Load previously saved examination board decisions
        decisions = repository.load();
    }

    /**
     * Retrieves a student's results for a particular programme
     * up to and including the selected academic year.
     *
     * @param registration registration being reviewed
     * @return results associated with the programme
     */
    public List<ModuleResult> programmeResults(Registration registration) {
        List<ModuleResult> selected = new ArrayList<>();
        for (ModuleResult result : results.getResultsForStudent(registration.getStudentId())) {
            int year = Integer.parseInt(result.getSemester().substring(0, 4));
            // Find which programme the student was registered on when taking the module
            Registration old = registrations.findRegistration(registration.getStudentId(), year);
            // Exclude results from other programmes or later academic years
            if (year <= registration.getAcademicYear() && old != null
                    && old.getProgrammeCode().equalsIgnoreCase(registration.getProgrammeCode())) selected.add(result);
        }
        return selected;
    }

    /**
     * Calculates the QCA for a single academic year using
     * the existing QCA calculator.
     *
     * @param studentResults results belonging to the student
     * @param year starting year of the academic year
     * @return calculated annual QCA
     */
    public double calculateYearQca(List<ModuleResult> studentResults, int year) {
        List<ModuleResult> yearResults = new ArrayList<>();
        for (ModuleResult result : studentResults) {
            if (result.getSemester().startsWith(year + "-")) yearResults.add(result);
        }
        return qca.calculateQca(yearResults);
    }

    /**
     * Checks whether all expected module results have been submitted
     * for the student's registered years on the programme.
     *
     * @param registration registration being reviewed
     * @return true if all expected results are available
     */
    public boolean hasCompleteResults(Registration registration) {
        for (Registration old : registrations.getRegistrations()) {
            // Ignore registrations for other students, programmes or future years
            if (!old.getStudentId().equals(registration.getStudentId())
                    || !old.getProgrammeCode().equalsIgnoreCase(registration.getProgrammeCode())
                    || old.getAcademicYear() > registration.getAcademicYear()) continue;
            List<ProgrammeModule> expected = links.getExpectedModules(old);
            // A progression decision cannot be made without a configured curriculum
            if (expected.isEmpty()) return false;
            // Check that a result exists for every expected module
            for (ProgrammeModule module : expected) {
                if (results.findResult(old.getStudentId(), module.getModuleCode(),
                        old.getAcademicYear() + "-" + module.getSemester()) == null) return false;
            }
        }
        return true;
    }

    /**
     * Selects the appropriate progression rule based on
     * whether the programme is taught or research based.
     *
     * @param programme programme being reviewed
     * @return progression rule to be used
     */
    private ProgressionRule ruleFor(Programme programme) {
        if (programme.getProgrammeType().equalsIgnoreCase("Research"))
            return new ResearchProgressionRule();
        return new StandardProgressionRule();
    }

    /**
     * Calculates the student's current progression status.
     * Defers the decision if required results are missing.
     *
     * @param registration registration being reviewed
     * @return current progression status
     */
    public ProgressionStatus status(Registration registration) {
        if (!hasCompleteResults(registration)) return ProgressionStatus.INSUFFICIENT_RESULTS;
        return progression.checkProgression(programmeResults(registration),
                ruleFor(programmes.findProgramme(registration.getProgrammeCode())));
    }

    /**
     * Determines whether a student is eligible for an undergraduate
     * taught programme award and returns its classification.
     *
     * @param registration registration being reviewed
     * @return award classification or Not eligible
     */
    public String award(Registration registration) {
        Programme programme = programmes.findProgramme(registration.getProgrammeCode());
        // Only classify awards for eligible final year students
        if (registration.getYearOfStudy() != programme.getDurationYears()
                || !programme.getLevel().equalsIgnoreCase("Undergraduate")
                || !programme.getProgrammeType().equalsIgnoreCase("Taught")
                || status(registration) != ProgressionStatus.PROGRESS) return "Not eligible";
        // Check that the student has successfully completed each programme stage
        for (int stage = 1; stage <= programme.getDurationYears(); stage++) {
            boolean completed = false;
            for (Registration old : registrations.getRegistrations()) {
                if (old.getStudentId().equals(registration.getStudentId())
                        && old.getProgrammeCode().equalsIgnoreCase(registration.getProgrammeCode())
                        && old.getAcademicYear() <= registration.getAcademicYear()
                        && old.getYearOfStudy() == stage && hasCompleteResults(old)
                        && status(old) == ProgressionStatus.PROGRESS) completed = true;
            }
            if (!completed) return "Not eligible";
        }
        // Use the existing award classification based on cumulative programme QCA
        return AwardClassification.fromQca(qca.calculateQca(programmeResults(registration))).getDescription();
    }

    /**
     * Reviews all students registered on the selected programme
     * for a particular academic year.
     * Saves the outcome of the review to the board decisions CSV file.
     *
     * @param programmeCode programme being reviewed
     * @param academicYear academic year being reviewed
     * @throws IOException if the decisions cannot be saved
     */
    public void holdBoard(String programmeCode, int academicYear) throws IOException {
        Programme programme = programmes.findProgramme(programmeCode);
        if (programme == null) throw new IllegalArgumentException("Programme not found.");
        if (academicYear < 1900 || academicYear > 9999) throw new IllegalArgumentException("Invalid academic year.");
        // Store students who have all the results required for review
        List<Student> ready = new ArrayList<>();
        List<ModuleResult> boardResults = new ArrayList<>();
        List<BoardDecision> updated = new ArrayList<>(decisions);
        int count = 0;
        for (Registration registration : registrations.getRegistrations()) {
            // Only review registrations for the selected programme and academic year
            if (!registration.getProgrammeCode().equalsIgnoreCase(programmeCode)
                    || registration.getAcademicYear() != academicYear) continue;
            count++;
            List<ModuleResult> selected = programmeResults(registration);
            ProgressionStatus status = status(registration);
            // Defer progression decisions for students with missing results
            if (status == ProgressionStatus.INSUFFICIENT_RESULTS) {
                System.out.println(registration.getStudentId() + " | Insufficient results - decision deferred");
            } else {
                ready.add(students.findStudent(registration.getStudentId()));
                boardResults.addAll(selected);
            }
            // Remove the previous board decision before adding the updated decision
            for (int i = updated.size() - 1; i >= 0; i--) {
                BoardDecision decision = updated.get(i);
                if (decision.getStudentId().equals(registration.getStudentId())
                        && decision.getAcademicYear() == academicYear) {
                    updated.remove(i);
                }
            }
            updated.add(new BoardDecision(registration.getStudentId(), programme.getProgrammeCode(), academicYear,
                    qca.calculateQca(selected), status,
                    status == ProgressionStatus.PROGRESS 
                        ? award(registration).replace(",", "") : "Not eligible"));
        }
        if (count == 0) { System.out.println("No registrations for this programme and year."); return; }
        // Reuse the original board report for students with all required results.
        if (!ready.isEmpty()) board.holdExamBoard(ready, boardResults, ruleFor(programme));
        // Update the stored decisions after successfully saving to CSV
        repository.save(updated);
        decisions.clear();
        decisions.addAll(updated);
        System.out.println("Board review saved for " + count + " student(s).");
    }

    /**
     * Retrieves previously saved examination board decisions.
     *
     * @param studentId student to search for, or null for all students
     * @return list of matching board decisions
     */
    public List<BoardDecision> getDecisions(String studentId) {
        List<BoardDecision> selected = new ArrayList<>();
        for (BoardDecision decision : decisions) {
            if (studentId == null || decision.getStudentId().equals(studentId)) selected.add(decision);
        }
        return selected;
    }
}
