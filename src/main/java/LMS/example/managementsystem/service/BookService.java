package LMS.example.managementsystem.service;

import LMS.example.managementsystem.dto.LibraryDtos.BookRequest;
import LMS.example.managementsystem.dto.LibraryDtos.BookResponse;
import LMS.example.managementsystem.dto.MostBorrowedBook;
import LMS.example.managementsystem.entity.Author;
import LMS.example.managementsystem.entity.Book;
import LMS.example.managementsystem.entity.Publisher;
import LMS.example.managementsystem.enums.BorrowingStatus;
import LMS.example.managementsystem.repository.AuthorRepository;
import LMS.example.managementsystem.repository.BookRepository;
import LMS.example.managementsystem.repository.BorrowerRepository;
import LMS.example.managementsystem.repository.BorrowingRecordRepository;
import LMS.example.managementsystem.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;
    private final BorrowerRepository borrowerRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;

    @Transactional
    public BookResponse create(BookRequest req) {
        int available = req.availableCopies() != null ? req.availableCopies() : req.totalCopies();
        if (available > req.totalCopies()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "availableCopies cannot exceed totalCopies");
        }
        Book book = Book.builder()
                .title(req.title().trim())
                .isbn(req.isbn().trim())
                .publicationYear(req.publicationYear())
                .totalCopies(req.totalCopies())
                .availableCopies(available)
                .author(findAuthor(req.authorId()))
                .publisher(findPublisher(req.publisherId()))
                .build();
        return BookResponse.from(bookRepository.save(book));
    }

    public List<BookResponse> getAll() {
        return toResponses(bookRepository.findAllWithDetails());
    }

    public BookResponse getById(Long id) {
        return BookResponse.from(findOrThrow(id));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest req) {
        Book book = findOrThrow(id);
        int available = req.availableCopies() != null
                ? req.availableCopies()
                : Math.min(book.getAvailableCopies(), req.totalCopies());
        if (available > req.totalCopies()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "availableCopies cannot exceed totalCopies");
        }
        book.setTitle(req.title().trim());
        book.setIsbn(req.isbn().trim());
        book.setPublicationYear(req.publicationYear());
        book.setTotalCopies(req.totalCopies());
        book.setAvailableCopies(available);
        book.setAuthor(findAuthor(req.authorId()));
        book.setPublisher(findPublisher(req.publisherId()));
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = findOrThrow(id);
        if (borrowingRecordRepository.existsByBookId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete book with borrowing records");
        }
        bookRepository.delete(book);
    }

    public List<BookResponse> findByAuthorName(String name) {
        return toResponses(bookRepository.findByAuthorNameContainingIgnoreCase(name.trim()));
    }

    public List<BookResponse> findBorrowedByBorrowerId(Long borrowerId, boolean activeOnly) {
        if (!borrowerRepository.existsById(borrowerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Borrower not found: " + borrowerId);
        }
        List<Book> books = activeOnly
                ? bookRepository.findActiveBorrowedBooksByBorrowerId(borrowerId, BorrowingStatus.RETURNED)
                : bookRepository.findAllBorrowedBooksByBorrowerId(borrowerId);
        return toResponses(books);
    }

    public List<BookResponse> findByPublisherId(Long publisherId) {
        if (!publisherRepository.existsById(publisherId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Publisher not found: " + publisherId);
        }
        return toResponses(bookRepository.findByPublisherId(publisherId));
    }

    public List<BookResponse> findByPublisherName(String name) {
        return toResponses(bookRepository.findByPublisherNameContainingIgnoreCase(name.trim()));
    }

    public List<MostBorrowedBook> findMostBorrowedTop10() {
        return borrowingRecordRepository.findTopBorrowedBooks(PageRequest.of(0, 10));
    }

    public List<BookResponse> findBorrowedInDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startDate must be on or before endDate");
        }
        return toResponses(bookRepository.findBooksBorrowedInDateRange(startDate, endDate));
    }

    private Book findOrThrow(Long id) {
        return bookRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + id));
    }

    private Author findAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found: " + id));
    }

    private Publisher findPublisher(Long id) {
        return publisherRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Publisher not found: " + id));
    }

    private List<BookResponse> toResponses(List<Book> books) {
        return books.stream().map(BookResponse::from).toList();
    }
}
