package ulrecords.service;

import java.util.ArrayList;
import java.util.List;
import ulrecords.model.ModuleResult;
import ulrecords.model.ProgressionStatus;
import ulrecords.model.Student;

/**
 * Holds an exam board: reviews the progression of every student at once
 * and reports which students do not meet the minimum academic standards.
 *
 * @author Tadhg Bryant
 * @version 28 Nov 2026
 */
public class ExamBoardService {

    /** Used to decide each student's progression status. */
    private ProgressionService progressionService;

    /** Used to work out each student's QCA for the report. */
    private QcaCalculator qcaCalculator;

    /**
     * Creates an ExamBoardService.
     *
     * @param progressionService the service used to decide progression
     * @param qcaCalculator the calculator used to work out QCAs
     */
    public ExamBoardService(ProgressionService progressionService,
                            QcaCalculator qcaCalculator) {
        this.progressionService = progressionService;
        this.qcaCalculator = qcaCalculator;
    }

    /**
     * Finds all the results that belong to one student.
     *
     * @param studentId the ID of the student
     * @param allResults every result in the system
     * @return a list of only that student's results
     */
    private List<ModuleResult> getResultsForStudent(String studentId,
                                                    List<ModuleResult> allResults) {
        List<ModuleResult> studentResults = new ArrayList<>();
        for (ModuleResult result : allResults) {
            if (result.getStudentId().equals(studentId)) {
                studentResults.add(result);
            }
        }
        return studentResults;
    }

    /**
     * Holds an exam board. Prints each student's ID, name, QCA and
     * progression decision, then the number of students who do not
     * meet the minimum standards. Students with no results are skipped.
     *
     * @param students the students to review
     * @param allResults every result in the system
     * @param rule the progression rule for these students' programme
     */
    public void holdExamBoard(List<Student> students, List<ModuleResult> allResults, 
        ProgressionRule rule) {
        System.out.println("===== Exam Board =====");
        int notProgressing = 0;

        for (Student student : students) {
            List<ModuleResult> studentResults =
                    getResultsForStudent(student.getStudentId(), allResults);

            if (studentResults.isEmpty()) {
                continue;
            }

            double qca = qcaCalculator.calculateQca(studentResults);
            ProgressionStatus status = progressionService.checkProgression(studentResults, rule);
            System.out.printf("%s | %s | QCA %.2f | %s%n",
                    student.getStudentId(), student.getFullName(),
                    qca, status.getDescription());

            if (status != ProgressionStatus.PROGRESS) {
                notProgressing++;
            }
        }

        System.out.println();
        System.out.println(notProgressing + " student(s) do not meet the minimum standards.");
    }
}