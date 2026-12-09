package LMS.example.managementsystem.controller;

import LMS.example.managementsystem.dto.LibraryDtos.BookResponse;
import LMS.example.managementsystem.dto.LibraryDtos.PublisherRequest;
import LMS.example.managementsystem.dto.LibraryDtos.PublisherResponse;
import LMS.example.managementsystem.service.BookService;
import LMS.example.managementsystem.service.PublisherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {

    private final PublisherService publisherService;
    private final BookService bookService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublisherResponse create(@Valid @RequestBody PublisherRequest req) {
        return publisherService.create(req);
    }

    @GetMapping
    public List<PublisherResponse> getAll() {
        return publisherService.getAll();
    }

    @GetMapping("/{id}")
    public PublisherResponse getById(@PathVariable Long id) {
        return publisherService.getById(id);
    }

    @PutMapping("/{id}")
    public PublisherResponse update(@PathVariable Long id, @Valid @RequestBody PublisherRequest req) {
        return publisherService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        publisherService.delete(id);
    }

    @GetMapping("/{publisherId}/books")
    public List<BookResponse> booksByPublisher(@PathVariable Long publisherId) {
        return bookService.findByPublisherId(publisherId);
    }
}
