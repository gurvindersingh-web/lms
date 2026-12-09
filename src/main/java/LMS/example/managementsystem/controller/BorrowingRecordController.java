package LMS.example.managementsystem.controller;

import LMS.example.managementsystem.dto.LibraryDtos.BorrowingRequest;
import LMS.example.managementsystem.dto.LibraryDtos.BorrowingResponse;
import LMS.example.managementsystem.service.BorrowingRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowings")
@RequiredArgsConstructor
public class BorrowingRecordController {

    private final BorrowingRecordService borrowingRecordService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowingResponse create(@Valid @RequestBody BorrowingRequest req) {
        return borrowingRecordService.create(req);
    }

    @GetMapping
    public List<BorrowingResponse> getAll() {
        return borrowingRecordService.getAll();
    }

    @GetMapping("/{id}")
    public BorrowingResponse getById(@PathVariable Long id) {
        return borrowingRecordService.getById(id);
    }

    @PutMapping("/{id}")
    public BorrowingResponse update(@PathVariable Long id, @Valid @RequestBody BorrowingRequest req) {
        return borrowingRecordService.update(id, req);
    }

    @PatchMapping("/{id}/return")
    public BorrowingResponse markReturned(@PathVariable Long id) {
        return borrowingRecordService.markReturned(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        borrowingRecordService.delete(id);
    }

    @GetMapping("/overdue")
    public List<BorrowingResponse> overdue() {
        return borrowingRecordService.findOverdue();
    }
}
