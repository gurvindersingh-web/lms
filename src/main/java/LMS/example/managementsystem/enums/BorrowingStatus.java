package LMS.example.managementsystem.enums;

/**
 * Tracks the current state of a borrowing transaction.
 * Stored as text (STRING) in the database so enum reordering never breaks existing rows.
 */
public enum BorrowingStatus {
    BORROWED,
    RETURNED,
    OVERDUE
}
