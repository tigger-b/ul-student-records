package ulrecords.service;

import java.util.ArrayList;
import java.util.List;
import ulrecords.model.ModuleResult;
import ulrecords.model.Student;

/**
 * Generates and prints a student's academic transcript, showing their
 * module results grouped by semester, each semester's QCA, and their
 * overall QCA.
 *
 * @author Tadhg Bryant
 * @version 21 Nov 2026 
 */

public class TranscriptService {
    /** The calculator used to work out semester and overall QCAs. */
    private QcaCalculator qcaCalculator;

    /**
     * Creates a TranscriptService that uses the given QCA calculator.
     *
     * @param qcaCalculator the calculator used to work out QCAs
     */
    public TranscriptService(QcaCalculator qcaCalculator) 
    {
        this.qcaCalculator = qcaCalculator;
    }

    /** 
     * Prints a full transcript for a student. Results are grouped 
     * by semester, with each semester's QCA shown after the modules,
     * and the overall QCA shown at the end 
     * 
     * @param student the students whose transcript it is 
     * @param results all of the student's module results 
     */
    public void printTranscript(Student student, List<ModuleResult> results)
    {
        System.out.println("==== UL Transcript ====");
        System.out.println("Student: " + student.getFullName());
        System.out.println("ID: " + student.getStudentId());

        List<String> semesters = new ArrayList<>();
        for (ModuleResult result : results) {
            if (!semesters.contains(result.getSemester())) {
                semesters.add(result.getSemester());
            }
        }

        for (String semester : semesters) {
            System.out.println();
            System.out.println("---" + semester + "---");

            for(ModuleResult result : results) {
                if (result.getSemester().equals(semester)) {
                    System.out.println(result.getModuleCode() + "  "
                        + result.getGrade() + "  "
                        + result.getCredits() + " credits");
                }
            }

            double semesterQca = qcaCalculator.calculateSemesterQca(results, semester);
            System.out.printf("Semester QCA: %.2f%n", semesterQca);
        }

        System.out.println();
        System.out.printf("Overall QCA: %.2f%n", qcaCalculator.calculateQca(results));

    }
}

