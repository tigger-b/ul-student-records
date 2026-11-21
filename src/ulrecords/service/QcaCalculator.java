package ulrecords.service;
import java.util.List;
import ulrecords.model.ModuleResult;

/**
 * Calculates a student's QCA (Quality Credit Average) using UL's rules.
 *
 * @author Tadhg Bryant
 * @version 21 Nov 2026
 */

public class QcaCalculator {
    
    public double calculateQca(List<ModuleResult> results) 
    {
        /**
         * Calculates the QCA for a list of module results. 
         * QCA = total (quality points x credit) / total credits. 
         * 
         * @param results the module results to include 
         * @param the QCA, or 0 if there are no credits 
         */
        double totalPoints = 0;
        double totalCredit = 0;
        
        for (ModuleResult result : results) 
        {
            totalPoints += result.getGrade().getQualityPoints() *result.getCredits();
            totalCredits += result.getCredits();
        }
        
        if (totalCredits == 0) 
        {
            return 0;
        }
        
        return totalPoints / totalCredits;
    }
       
}
