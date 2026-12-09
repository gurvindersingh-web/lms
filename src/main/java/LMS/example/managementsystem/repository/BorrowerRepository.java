package LMS.example.managementsystem.repository;

import LMS.example.managementsystem.entity.Borrower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository for Borrower CRUD plus Query #5 (borrowers who borrowed a specific book).
 */
public interface BorrowerRepository extends JpaRepository<Borrower, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    /**
     * Query #5: Find distinct borrowers who borrowed a specific book.
     */
    @Query("""
        SELECT DISTINCT bw FROM Borrower bw
        JOIN BorrowingRecord br ON br.borrower = bw
        WHERE br.book.id = :bookId
    """)
    List<Borrower> findBorrowersByBookId(@Param("bookId") Long bookId);
}
