package LMS.example.managementsystem.service;

import LMS.example.managementsystem.dto.LibraryDtos.BorrowingRequest;
import LMS.example.managementsystem.dto.LibraryDtos.BorrowingResponse;
import LMS.example.managementsystem.entity.Book;
import LMS.example.managementsystem.entity.Borrower;
import LMS.example.managementsystem.entity.BorrowingRecord;
import LMS.example.managementsystem.enums.BorrowingStatus;
import LMS.example.managementsystem.repository.BookRepository;
import LMS.example.managementsystem.repository.BorrowerRepository;
import LMS.example.managementsystem.repository.BorrowingRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BorrowingRecordService {

    private final BorrowingRecordRepository recordRepository;
    private final BorrowerRepository borrowerRepository;
    private final BookRepository bookRepository;

    @Transactional
    public BorrowingResponse create(BorrowingRequest req) {
        Borrower borrower = findBorrower(req.borrowerId());
        Book book = findBook(req.bookId());

        LocalDate borrowDate = req.borrowDate() != null ? req.borrowDate() : LocalDate.now();
        LocalDate returnDate = req.returnDate() != null ? req.returnDate() : borrowDate.plusDays(14);
        if (returnDate.isBefore(borrowDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "returnDate cannot be before borrowDate");
        }

        BorrowingStatus status = req.status() != null ? req.status() : BorrowingStatus.BORROWED;
        if (status != BorrowingStatus.RETURNED) {
            adjustStock(book, -1);
        }

        BorrowingRecord record = BorrowingRecord.builder()
                .borrower(borrower)
                .book(book)
                .borrowDate(borrowDate)
                .returnDate(returnDate)
                .status(status)
                .build();
        return BorrowingResponse.from(recordRepository.save(record));
    }

    public List<BorrowingResponse> getAll() {
        return recordRepository.findAllWithDetails().stream().map(BorrowingResponse::from).toList();
    }

    public BorrowingResponse getById(Long id) {
        return BorrowingResponse.from(findOrThrow(id));
    }

    @Transactional
    public BorrowingResponse update(Long id, BorrowingRequest req) {
        BorrowingRecord record = findOrThrow(id);
        Borrower borrower = findBorrower(req.borrowerId());
        Book oldBook = record.getBook();
        Book newBook = findBook(req.bookId());

        LocalDate borrowDate = req.borrowDate() != null ? req.borrowDate() : record.getBorrowDate();
        LocalDate returnDate = req.returnDate() != null ? req.returnDate() : record.getReturnDate();
        if (returnDate.isBefore(borrowDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "returnDate cannot be before borrowDate");
        }

        BorrowingStatus oldStatus = record.getStatus();
        BorrowingStatus newStatus = req.status() != null ? req.status() : oldStatus;
        syncStockOnUpdate(oldBook, oldStatus, newBook, newStatus);

        record.setBorrower(borrower);
        record.setBook(newBook);
        record.setBorrowDate(borrowDate);
        record.setReturnDate(returnDate);
        record.setStatus(newStatus);
        return BorrowingResponse.from(recordRepository.save(record));
    }

    @Transactional
    public BorrowingResponse markReturned(Long id) {
        BorrowingRecord record = findOrThrow(id);
        if (record.getStatus() == BorrowingStatus.RETURNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book is already returned");
        }
        adjustStock(record.getBook(), 1);
        record.setStatus(BorrowingStatus.RETURNED);
        return BorrowingResponse.from(recordRepository.save(record));
    }

    @Transactional
    public void delete(Long id) {
        BorrowingRecord record = findOrThrow(id);
        if (record.getStatus() != BorrowingStatus.RETURNED) {
            adjustStock(record.getBook(), 1);
        }
        recordRepository.delete(record);
    }

    public List<BorrowingResponse> findOverdue() {
        return recordRepository.findOverdueBorrowings(LocalDate.now(), BorrowingStatus.RETURNED)
                .stream().map(BorrowingResponse::from).toList();
    }

    public List<BorrowingResponse> findHistoryByBorrowerId(Long borrowerId) {
        if (!borrowerRepository.existsById(borrowerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Borrower not found: " + borrowerId);
        }
        return recordRepository.findHistoryByBorrowerId(borrowerId)
                .stream().map(BorrowingResponse::from).toList();
    }

    private void syncStockOnUpdate(Book oldBook, BorrowingStatus oldStatus, Book newBook, BorrowingStatus newStatus) {
        boolean wasActive = oldStatus != BorrowingStatus.RETURNED;
        boolean nowActive = newStatus != BorrowingStatus.RETURNED;
        if (oldBook.getId().equals(newBook.getId())) {
            if (wasActive && !nowActive) adjustStock(oldBook, 1);
            else if (!wasActive && nowActive) adjustStock(oldBook, -1);
            return;
        }
        if (wasActive) adjustStock(oldBook, 1);
        if (nowActive) adjustStock(newBook, -1);
    }

    private void adjustStock(Book book, int delta) {
        int next = book.getAvailableCopies() + delta;
        if (next < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No copies available for: " + book.getTitle());
        }
        book.setAvailableCopies(Math.min(next, book.getTotalCopies()));
        bookRepository.save(book);
    }

    private BorrowingRecord findOrThrow(Long id) {
        return recordRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "BorrowingRecord not found: " + id));
    }

    private Borrower findBorrower(Long id) {
        return borrowerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Borrower not found: " + id));
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + id));
    }
}
