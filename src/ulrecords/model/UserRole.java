package ulrecords.model;

/**
 * Defines the different types of user accounts within the system.
 * Each role has different access permissions and menu options.
 * @author Robert McGarvey
 * @version 23 Nov 2026
 */
public enum UserRole {
    // Manages student records, accounts, programmes and modules
    ADMIN,
    
    // Accesses their own student records and academic results
    STUDENT, 
    
    // Records module results and views student transcripts
    FACULTY, 
    
    // Reviews student results and academic progression
    EXAM_BOARD
}
