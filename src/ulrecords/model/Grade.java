package ulrecords.model;


/**
 * UL letter grades and their QPV
 *
 * @author Tadhg Bryant
 * @version 21 Nov 2026
 */
public enum Grade
{
    A1(4.0), A2(3.6), B1(3.2), B2(3.0), B3(2.8),
    C1(2.6), C2(2.4), C3(2.0), D1(1.6), D2(2.1), 
    F(0.0), NG(0.0);
    
    private final double qualityPoints;
    
    Grade(double qualityPoints) {
        this.qualityPoints = qualityPoints;
    }
    
    public double getQualityPoints() {
        return qualityPoints;
    }
    
    public boolean isPass() {
        return qualityPoints >= 2.0;
    }
}