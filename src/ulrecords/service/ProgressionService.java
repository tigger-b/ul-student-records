package ulrecords.service;

import java.util.List;
import ulrecords.model.ModuleResult;
import ulrecords.model.ProgressionStatus;

/**
 * Decides whether a student meets the minimum academic standards to
 * progress, based on their QCA and whether they failed any modules.
 * The final decision is made by a ProgressionRule, so different
 * programme types can use different minimum QCAs.
 *
 * @author Tadhg Bryant
 * @version 28 Nov 2026
 */
public class ProgressionService {

    /** The calculator used to work out the student's QCA. */
    private QcaCalculator qcaCalculator;

    /**
     * Creates a ProgressionService that uses the given QCA calculator.
     *
     * @param qcaCalculator the calculator used to work out QCAs
     */
    public ProgressionService(QcaCalculator qcaCalculator) {
        this.qcaCalculator = qcaCalculator;
    }

    /**
     * Works out a student's progression decision using the given rule.
     *
     * @param results the student's module results
     * @param rule the progression rule for the student's programme
     * @return the progression decision
     */
    public ProgressionStatus checkProgression(List<ModuleResult> results,
                                              ProgressionRule rule) {
        double qca = qcaCalculator.calculateQca(results);

        boolean hasFail = false;
        for (ModuleResult result : results) {
            if (!result.getGrade().earnsCredit()) {
                hasFail = true;
            }
        }

        return rule.decide(qca, hasFail);
    }
}