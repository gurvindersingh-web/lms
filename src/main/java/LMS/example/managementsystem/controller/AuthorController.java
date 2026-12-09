package LMS.example.managementsystem.controller;

import LMS.example.managementsystem.dto.AuthorBookCount;
import LMS.example.managementsystem.dto.LibraryDtos.AuthorRequest;
import LMS.example.managementsystem.dto.LibraryDtos.AuthorResponse;
import LMS.example.managementsystem.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest req) {
        return authorService.create(req);
    }

    @GetMapping
    public List<AuthorResponse> getAll() {
        return authorService.getAll();
    }

    @GetMapping("/{id}")
    public AuthorResponse getById(@PathVariable Long id) {
        return authorService.getById(id);
    }

    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable Long id, @Valid @RequestBody AuthorRequest req) {
        return authorService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        authorService.delete(id);
    }

    @GetMapping("/book-counts")
    public List<AuthorBookCount> countBooksPerAuthor() {
        return authorService.countBooksPerAuthor();
    }

    @GetMapping("/without-books")
    public List<AuthorResponse> authorsWithoutBooks() {
        return authorService.findAuthorsWithNoBooks();
    }
}
