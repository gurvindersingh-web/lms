package LMS.example.managementsystem.repository;

import LMS.example.managementsystem.dto.MostBorrowedBook;
import LMS.example.managementsystem.entity.BorrowingRecord;
import LMS.example.managementsystem.enums.BorrowingStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {

    boolean existsByBookId(Long bookId);

    boolean existsByBorrowerId(Long borrowerId);

    @Query("SELECT br FROM BorrowingRecord br JOIN FETCH br.borrower JOIN FETCH br.book")
    List<BorrowingRecord> findAllWithDetails();

    @Query("SELECT br FROM BorrowingRecord br JOIN FETCH br.borrower JOIN FETCH br.book WHERE br.id = :id")
    Optional<BorrowingRecord> findByIdWithDetails(@Param("id") Long id);

    // Query #3: Find overdue borrowings (returnDate < currentDate and status != RETURNED)
    @Query("""
        SELECT br FROM BorrowingRecord br
        JOIN FETCH br.borrower
        JOIN FETCH br.book
        WHERE br.returnDate < :currentDate AND br.status <> :returnedStatus
    """)
    List<BorrowingRecord> findOverdueBorrowings(
            @Param("currentDate") LocalDate currentDate,
            @Param("returnedStatus") BorrowingStatus returnedStatus
    );

    // Query #7: Find borrowing history of a borrower
    @Query("""
        SELECT br FROM BorrowingRecord br
        JOIN FETCH br.borrower
        JOIN FETCH br.book
        WHERE br.borrower.id = :borrowerId
        ORDER BY br.borrowDate DESC, br.id DESC
    """)
    List<BorrowingRecord> findHistoryByBorrowerId(@Param("borrowerId") Long borrowerId);

    // Query #8: Find most borrowed books (pass PageRequest.of(0, 10) for top 10)
    @Query("""
        SELECT new LMS.example.managementsystem.dto.MostBorrowedBook(
            b.id, b.title, b.isbn, COUNT(br)
        )
        FROM BorrowingRecord br JOIN br.book b
        GROUP BY b.id, b.title, b.isbn
        ORDER BY COUNT(br) DESC
    """)
    List<MostBorrowedBook> findTopBorrowedBooks(Pageable pageable);
}
