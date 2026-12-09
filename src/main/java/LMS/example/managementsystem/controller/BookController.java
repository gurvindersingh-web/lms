package LMS.example.managementsystem.controller;

import LMS.example.managementsystem.dto.LibraryDtos.BookRequest;
import LMS.example.managementsystem.dto.LibraryDtos.BookResponse;
import LMS.example.managementsystem.dto.LibraryDtos.BorrowerResponse;
import LMS.example.managementsystem.dto.MostBorrowedBook;
import LMS.example.managementsystem.service.BookService;
import LMS.example.managementsystem.service.BorrowerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final BorrowerService borrowerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse create(@Valid @RequestBody BookRequest req) {
        return bookService.create(req);
    }

    @GetMapping
    public List<BookResponse> getAll() {
        return bookService.getAll();
    }

    @GetMapping("/{id}")
    public BookResponse getById(@PathVariable Long id) {
        return bookService.getById(id);
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest req) {
        return bookService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookService.delete(id);
    }

    @GetMapping("/by-author")
    public List<BookResponse> byAuthor(@RequestParam String name) {
        return bookService.findByAuthorName(name);
    }

    @GetMapping("/by-publisher")
    public List<BookResponse> byPublisherName(@RequestParam String name) {
        return bookService.findByPublisherName(name);
    }

    @GetMapping("/{bookId}/borrowers")
    public List<BorrowerResponse> borrowersOfBook(@PathVariable Long bookId) {
        return borrowerService.findByBookId(bookId);
    }

    @GetMapping("/most-borrowed")
    public List<MostBorrowedBook> mostBorrowedTop10() {
        return bookService.findMostBorrowedTop10();
    }

    @GetMapping("/borrowed-between")
    public List<BookResponse> borrowedBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return bookService.findBorrowedInDateRange(startDate, endDate);
    }
}
