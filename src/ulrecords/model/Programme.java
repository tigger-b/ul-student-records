package ulrecords.model;

/**
 * Represents a university programme in the records system.
 * @author Alex Daly
 * @version 27 Nov 2026
 */

public class Programme {
 
    private String programmeName;
    private String programmeCode;
    private String level;
    private int durationYears;
    private String programmeType;
    private String department;

    public Programme(String programmeCode, String programmeName, String level, int durationYears, String programmeType, String department) {
        this.programmeCode = programmeCode;
        this.programmeName = programmeName;
        this.level = level;
        this.durationYears = durationYears;
        this.programmeType = programmeType;
        this.department = department;
    }

    public String getProgrammeName() {
        return programmeName;
    }

    public String getProgrammeCode() {
        return programmeCode;
    }

    public String getLevel() {
        return level;
    }

    public int getDurationYears() {
        return durationYears;
    }

    public String getProgrammeType() {
        return programmeType;
    }
    public String getDepartment() {
        return department;
    }
}