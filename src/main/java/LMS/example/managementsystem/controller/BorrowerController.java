package LMS.example.managementsystem.controller;

import LMS.example.managementsystem.dto.LibraryDtos.BookResponse;
import LMS.example.managementsystem.dto.LibraryDtos.BorrowerRequest;
import LMS.example.managementsystem.dto.LibraryDtos.BorrowerResponse;
import LMS.example.managementsystem.dto.LibraryDtos.BorrowingResponse;
import LMS.example.managementsystem.service.BookService;
import LMS.example.managementsystem.service.BorrowerService;
import LMS.example.managementsystem.service.BorrowingRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowers")
@RequiredArgsConstructor
public class BorrowerController {

    private final BorrowerService borrowerService;
    private final BookService bookService;
    private final BorrowingRecordService borrowingRecordService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowerResponse create(@Valid @RequestBody BorrowerRequest req) {
        return borrowerService.create(req);
    }

    @GetMapping
    public List<BorrowerResponse> getAll() {
        return borrowerService.getAll();
    }

    @GetMapping("/{id}")
    public BorrowerResponse getById(@PathVariable Long id) {
        return borrowerService.getById(id);
    }

    @PutMapping("/{id}")
    public BorrowerResponse update(@PathVariable Long id, @Valid @RequestBody BorrowerRequest req) {
        return borrowerService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        borrowerService.delete(id);
    }

    @GetMapping("/{borrowerId}/borrowed-books")
    public List<BookResponse> borrowedBooks(
            @PathVariable Long borrowerId,
            @RequestParam(defaultValue = "true") boolean activeOnly
    ) {
        return bookService.findBorrowedByBorrowerId(borrowerId, activeOnly);
    }

    @GetMapping("/{borrowerId}/history")
    public List<BorrowingResponse> borrowingHistory(@PathVariable Long borrowerId) {
        return borrowingRecordService.findHistoryByBorrowerId(borrowerId);
    }
}
