package LMS.example.managementsystem.service;

import LMS.example.managementsystem.dto.AuthorBookCount;
import LMS.example.managementsystem.dto.LibraryDtos.AuthorRequest;
import LMS.example.managementsystem.dto.LibraryDtos.AuthorResponse;
import LMS.example.managementsystem.entity.Author;
import LMS.example.managementsystem.repository.AuthorRepository;
import LMS.example.managementsystem.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    @Transactional
    public AuthorResponse create(AuthorRequest req) {
        Author author = Author.builder()
                .name(req.name().trim())
                .email(req.email().trim())
                .nationality(req.nationality())
                .build();
        return AuthorResponse.from(authorRepository.save(author));
    }

    public List<AuthorResponse> getAll() {
        return authorRepository.findAllWithProfile().stream().map(AuthorResponse::from).toList();
    }

    public AuthorResponse getById(Long id) {
        return AuthorResponse.from(findOrThrow(id));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest req) {
        Author author = findOrThrow(id);
        author.setName(req.name().trim());
        author.setEmail(req.email().trim());
        author.setNationality(req.nationality());
        return AuthorResponse.from(authorRepository.save(author));
    }

    @Transactional
    public void delete(Long id) {
        Author author = findOrThrow(id);
        if (bookRepository.existsByAuthorId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete author with existing books");
        }
        authorRepository.delete(author);
    }

    public List<AuthorBookCount> countBooksPerAuthor() {
        return authorRepository.countBooksPerAuthor();
    }

    public List<AuthorResponse> findAuthorsWithNoBooks() {
        return authorRepository.findAuthorsWithNoBooks().stream().map(AuthorResponse::from).toList();
    }

    private Author findOrThrow(Long id) {
        return authorRepository.findByIdWithProfile(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found: " + id));
    }
}
