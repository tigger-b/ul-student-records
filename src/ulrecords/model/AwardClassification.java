package ulrecords.model;

/**
 * Award classifications for bachelor's degrees, based on final
 * cumulative QCA (Handbook of Academic Regulations 2026/27, MS 2.6.2).
 *
 * @author Tadhg Bryant
 * @version 28 Nov 2026
 */
public enum AwardClassification {
    FIRST_CLASS(3.30, "First Class Honours"),
    SECOND_CLASS_GRADE_1(2.90, "Second Class Honours, Grade 1 (2.1)"),
    SECOND_CLASS_GRADE_2(2.50, "Second Class Honours, Grade 2 (2.2)"),
    THIRD_CLASS(2.00, "Third Class Honours"),
    NO_AWARD(0.00, "Does not meet the requirements for an award");

    /** The minimum QCA needed for this classification. */
    private final double minimumQca;

    /** A readable name for this classification. */
    private final String description;

    /**
     * Creates an award classification.
     *
     * @param minimumQca the minimum QCA needed
     * @param description a readable name for the award
     */
    AwardClassification(double minimumQca, String description) {
        this.minimumQca = minimumQca;
        this.description = description;
    }

    /**
     * Gets the minimum QCA needed for this classification.
     *
     * @return the minimum QCA
     */
    public double getMinimumQca() {
        return minimumQca;
    }

    /**
     * Gets the readable name of this classification.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Works out the award classification for a final QCA.
     *
     * @param qca the student's final cumulative QCA
     * @return the highest classification the QCA qualifies for
     */
    public static AwardClassification fromQca(double qca) {
        for (AwardClassification award : values()) {
            if (qca >= award.getMinimumQca()) {
                return award;
            }
        }
        return NO_AWARD;
    }
}