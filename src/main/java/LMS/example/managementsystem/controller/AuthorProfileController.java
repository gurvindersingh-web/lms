package LMS.example.managementsystem.controller;

import LMS.example.managementsystem.dto.LibraryDtos.AuthorProfileRequest;
import LMS.example.managementsystem.dto.LibraryDtos.AuthorProfileResponse;
import LMS.example.managementsystem.service.AuthorProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/author-profiles")
@RequiredArgsConstructor
public class AuthorProfileController {

    private final AuthorProfileService profileService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorProfileResponse create(@Valid @RequestBody AuthorProfileRequest req) {
        return profileService.create(req);
    }

    @GetMapping
    public List<AuthorProfileResponse> getAll() {
        return profileService.getAll();
    }

    @GetMapping("/{id}")
    public AuthorProfileResponse getById(@PathVariable Long id) {
        return profileService.getById(id);
    }

    @GetMapping("/by-author/{authorId}")
    public AuthorProfileResponse getByAuthor(@PathVariable Long authorId) {
        return profileService.getByAuthorId(authorId);
    }

    @PutMapping("/{id}")
    public AuthorProfileResponse update(@PathVariable Long id, @Valid @RequestBody AuthorProfileRequest req) {
        return profileService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        profileService.delete(id);
    }
}
