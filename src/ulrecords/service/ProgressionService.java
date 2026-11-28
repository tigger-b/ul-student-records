package ulrecords.service;

import java.util.List;
import ulrecords.model.ModuleResult;
import ulrecords.model.ProgressionStatus;

/**
 * Decides whether a student meets the minimum academic standards to
 * progress, based on their QCA and whether they failed any modules.
 *
 * Assumptions (based on UL Handbook of Academic Regulations 2026/27, AR 1.5.3):
 * a QCA below 2.00 means repeat the year; a QCA of 2.00 or more with any
 * F or NG grades means repeat those modules; otherwise the student progresses.
 *
 * @author Tadhg Bryant
 * @version 23 Nov 2026
 */


public class ProgressionService {
    /** The minimum QCA needed to progress. */
    private static final double MIN_QCA = 2.0;
    
    private QcaCalculator qcaCalculator; 
    /**
     * Creates a ProgressionService that uses the QCA calculator 
     * 
     * @param qcaCalcultor the calcualator used to work out a QCA
     */
    public ProgressionService(QcaCalculator qcaCalculator) {
        this.qcaCalculator = qcaCalculator;
    }
    
    /**
     * Works out a student's progression decision 
     * 
     * @param result the student's module result 
     * @return the progression decision 
     */
    public ProgressionStatus checkProgression(List<ModuleResult> results) {
        double qca = qcaCalculator.calculateQca(results);
    
    
        boolean hasFail = false;
        for (ModuleResult result : results) {
            if (!result.getGrade().earnsCredit()) {
                hasFail = true;
            }
        }
    
        if (qca < MIN_QCA) {
            return ProgressionStatus.REPEAT_YEAR;
        }
    
        if (hasFail) {
            return ProgressionStatus.REPEAT_MODULES;
        }
    
        return ProgressionStatus.PROGRESS;
    }
}
