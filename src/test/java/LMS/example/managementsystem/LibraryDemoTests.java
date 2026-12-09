package LMS.example.managementsystem;

import LMS.example.managementsystem.dto.LibraryDtos.BorrowingRequest;
import LMS.example.managementsystem.dto.LibraryDtos.BorrowingResponse;
import LMS.example.managementsystem.entity.Author;
import LMS.example.managementsystem.entity.Book;
import LMS.example.managementsystem.entity.Borrower;
import LMS.example.managementsystem.entity.BorrowingRecord;
import LMS.example.managementsystem.entity.Publisher;
import LMS.example.managementsystem.enums.BorrowingStatus;
import LMS.example.managementsystem.repository.BookRepository;
import LMS.example.managementsystem.repository.BorrowerRepository;
import LMS.example.managementsystem.repository.BorrowingRecordRepository;
import LMS.example.managementsystem.service.BorrowingRecordService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibraryDemoTests {

    @Mock
    private BorrowingRecordRepository recordRepository;
    @Mock
    private BorrowerRepository borrowerRepository;
    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BorrowingRecordService borrowingRecordService;

    @Test
    void borrowAndReturnUpdatesBookStock() {
        Book book = Book.builder()
                .id(1L).title("Clean Code").isbn("978-1")
                .totalCopies(2).availableCopies(1)
                .author(Author.builder().id(1L).name("Robert Martin").email("r@example.com").build())
                .publisher(Publisher.builder().id(1L).name("Prentice Hall").build())
                .build();
        Borrower borrower = Borrower.builder()
                .id(1L).name("Alice").email("alice@example.com").membershipDate(LocalDate.now()).build();

        when(borrowerRepository.findById(1L)).thenReturn(Optional.of(borrower));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(recordRepository.save(any(BorrowingRecord.class))).thenAnswer(inv -> {
            BorrowingRecord r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        BorrowingResponse created = borrowingRecordService.create(
                new BorrowingRequest(1L, 1L, null, null, null)
        );
        assertEquals(BorrowingStatus.BORROWED, created.status());
        assertEquals(0, book.getAvailableCopies());

        // Second borrow when stock is 0 must fail
        assertThrows(ResponseStatusException.class,
                () -> borrowingRecordService.create(new BorrowingRequest(1L, 1L, null, null, null)));

        BorrowingRecord saved = BorrowingRecord.builder()
                .id(10L).borrower(borrower).book(book)
                .borrowDate(LocalDate.now()).returnDate(LocalDate.now().plusDays(14))
                .status(BorrowingStatus.BORROWED).build();
        when(recordRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(saved));

        BorrowingResponse returned = borrowingRecordService.markReturned(10L);
        assertEquals(BorrowingStatus.RETURNED, returned.status());
        assertEquals(1, book.getAvailableCopies());
    }
}
