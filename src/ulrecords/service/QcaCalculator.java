package ulrecords.service;

import java.util.ArrayList;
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
    
    /**
     * Calculates the QCA for a single semester. 
     * 
     * @param results all of a student's module results 
     * @param semester the semester to calcualte 
     * @return the QCA for that semester
     */
    public double calculateSemesterQca(List<ModuleResult> results, String semester)
    {
        List<ModuleResult> semesterResults = new ArrayList<>();
        
        for (ModuleResults result: resulst) {
            if (result.getSemester().equals(semester))
            {
                semesterResults.add(results);
            }
        }
        
        return calcualteQcz(semesterResults);
    }
       
}
