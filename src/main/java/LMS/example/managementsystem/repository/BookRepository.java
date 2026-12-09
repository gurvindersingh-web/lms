package LMS.example.managementsystem.repository;

import LMS.example.managementsystem.entity.Book;
import LMS.example.managementsystem.enums.BorrowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Book CRUD plus Queries #1, #2, #4, and #9.
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    boolean existsByAuthorId(Long authorId);

    boolean existsByPublisherId(Long publisherId);

    @Query("SELECT b FROM Book b JOIN FETCH b.author JOIN FETCH b.publisher")
    List<Book> findAllWithDetails();

    @Query("SELECT b FROM Book b JOIN FETCH b.author JOIN FETCH b.publisher WHERE b.id = :id")
    Optional<Book> findByIdWithDetails(@Param("id") Long id);

    /**
     * Query #1: Find all books by author name (case-insensitive partial match).
     */
    @Query("""
        SELECT b FROM Book b
        JOIN FETCH b.author a
        JOIN FETCH b.publisher
        WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%'))
    """)
    List<Book> findByAuthorNameContainingIgnoreCase(@Param("authorName") String authorName);

    /**
     * Query #2 (active): Find currently borrowed books by borrower ID (status != RETURNED).
     */
    @Query("""
        SELECT DISTINCT b FROM Book b
        JOIN FETCH b.author
        JOIN FETCH b.publisher
        JOIN BorrowingRecord br ON br.book = b
        WHERE br.borrower.id = :borrowerId
          AND br.status <> :returnedStatus
    """)
    List<Book> findActiveBorrowedBooksByBorrowerId(
            @Param("borrowerId") Long borrowerId,
            @Param("returnedStatus") BorrowingStatus returnedStatus
    );

    /**
     * Query #2 (all): Find all books ever borrowed by a borrower ID.
     */
    @Query("""
        SELECT DISTINCT b FROM Book b
        JOIN FETCH b.author
        JOIN FETCH b.publisher
        JOIN BorrowingRecord br ON br.book = b
        WHERE br.borrower.id = :borrowerId
    """)
    List<Book> findAllBorrowedBooksByBorrowerId(@Param("borrowerId") Long borrowerId);

    /**
     * Query #4 (by ID): Find books published by a specific publisher ID.
     */
    @Query("""
        SELECT b FROM Book b
        JOIN FETCH b.author
        JOIN FETCH b.publisher p
        WHERE p.id = :publisherId
    """)
    List<Book> findByPublisherId(@Param("publisherId") Long publisherId);

    /**
     * Query #4 (by name): Find books published by a specific publisher name.
     */
    @Query("""
        SELECT b FROM Book b
        JOIN FETCH b.author
        JOIN FETCH b.publisher p
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :publisherName, '%'))
    """)
    List<Book> findByPublisherNameContainingIgnoreCase(@Param("publisherName") String publisherName);

    /**
     * Query #9: Find books borrowed within a date range (inclusive).
     */
    @Query("""
        SELECT DISTINCT b FROM Book b
        JOIN FETCH b.author
        JOIN FETCH b.publisher
        JOIN BorrowingRecord br ON br.book = b
        WHERE br.borrowDate BETWEEN :startDate AND :endDate
    """)
    List<Book> findBooksBorrowedInDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
