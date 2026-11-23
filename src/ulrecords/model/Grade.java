package ulrecords.model;


/**
 * UL letter grades and their quality point values (QPV), based on
 * the Handbook of Academic Regulations 2026/27 (MS 2.5, Table 2.1).
 *
 * D1 is a compensating fail: it earns credit. F and NG earn no credit.
 *
 * @author Tadhg Bryant
 * @version 23 Nov 2026
 */
public enum Grade
{
    A1(4.0), A2(3.6), B1(3.2), B2(3.0), B3(2.8),
    C1(2.6), C2(2.4), C3(2.0), D1(1.6), 
    F(0.0), NG(0.0);
    
    /** The quality point value (QPV) for this grade. */
    private final double qualityPoints;
    
    /**
     * Creates a grade with its quality point value.
     * 
     * @param qualityPoints the QPV for this grade.
     */
    Grade(double qualityPoints) {
        this.qualityPoints = qualityPoints;
    }
    
    /**
     * Gets the quality point value for this grade 
     * 
     * @return the QPV
     */
    public double getQualityPoints() {
        return qualityPoints;
    }
    
    /**
     * Checks whether the grade earns credit. 
     * Every grade earns credit except F and NG
     * 
     * @return true if the grade earns credit 
     */
    public boolean earnsCredit() {
        return this != F && this != NG;
    }
}