package ulrecords.model;

/**
 * The possible progression decisions for a student after an exam board.
 *
 * @author Tadhg Bryant
 * @version 23 Nov 2026
 */
public enum ProgressionStatus {
    PROGRESS("Progress to next stage"),
    REPEAT_MODULES("Repeat failed modules"),
    REPEAT_YEAR("Repeat the year"),
    INSUFFICIENT_RESULTS("Insufficient results - decision deferred");

    private final String description;

    ProgressionStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
