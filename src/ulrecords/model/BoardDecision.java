package ulrecords.model;

/**
 * Stores the outcome of an examination board review
 * for a student in a particular academic year.
 * Retains the QCA, progression status and award classification
 * at the time of the review.
 *
 * @author Robert McGarvey
 * @version 29 Nov 2026
 */


/** Records the most recent board review for one student and academic year. */
public class BoardDecision {
    private final String studentId;
    private final String programmeCode;
    private final int academicYear;
    private final double qca;
    private final ProgressionStatus status;
    private final String award;

    /**
     * Creates a record of an examination board decision.
     * @param studentId ID of the student being reviewed
     * @param programmeCode student's programme
     * @param academicYear academic year being reviewed
     * @param qca calculated programme QCA
     * @param status progression decision
     * @param award award classification, if eligible
     */
    public BoardDecision(String studentId, String programmeCode, int academicYear,
                         double qca, ProgressionStatus status, String award) {
        this.studentId = studentId;
        this.programmeCode = programmeCode;
        this.academicYear = academicYear;
        this.qca = qca;
        this.status = status;
        this.award = award;
    }
    /** @return student ID */
    public String getStudentId() { return studentId; }
    /** @return programme code */
    public String getProgrammeCode() { return programmeCode; }
    /** @return academic year */
    public int getAcademicYear() { return academicYear; }
    /** @return QCA */
    public double getQca() { return qca; }
    /** @return progression status */
    public ProgressionStatus getStatus() { return status; }
    /** @return award classification */
    public String getAward() { return award; }
}
