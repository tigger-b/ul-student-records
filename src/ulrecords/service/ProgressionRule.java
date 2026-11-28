package ulrecords.service;

import ulrecords.model.ProgressionStatus;

/**
 * A rule for deciding whether a student can progress. Each type of
 * programme can have its own minimum QCA, but the decision steps
 * are the same for all of them.
 *
 * @author Tadhg Bryant
 * @version 28 Nov 2026
 */
public abstract class ProgressionRule {

    /**
     * Gets the minimum QCA needed to progress under this rule.
     * Each subclass must provide its own value.
     *
     * @return the minimum QCA
     */
    public abstract double getMinimumQca();

    /**
     * Decides a student's progression status.
     *
     * @param qca the student's QCA
     * @param hasFail true if the student has any F or NG grades
     * @return the progression decision
     */
    public ProgressionStatus decide(double qca, boolean hasFail) {
        if (qca < getMinimumQca()) {
            return ProgressionStatus.REPEAT_YEAR;
        }
        if (hasFail) {
            return ProgressionStatus.REPEAT_MODULES;
        }
        return ProgressionStatus.PROGRESS;
    }
}