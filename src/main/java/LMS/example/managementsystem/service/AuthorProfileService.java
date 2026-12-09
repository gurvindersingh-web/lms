package LMS.example.managementsystem.service;

import LMS.example.managementsystem.dto.LibraryDtos.AuthorProfileRequest;
import LMS.example.managementsystem.dto.LibraryDtos.AuthorProfileResponse;
import LMS.example.managementsystem.entity.Author;
import LMS.example.managementsystem.entity.AuthorProfile;
import LMS.example.managementsystem.repository.AuthorProfileRepository;
import LMS.example.managementsystem.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorProfileService {

    private final AuthorProfileRepository profileRepository;
    private final AuthorRepository authorRepository;

    @Transactional
    public AuthorProfileResponse create(AuthorProfileRequest req) {
        Author author = authorRepository.findById(req.authorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found: " + req.authorId()));

        if (profileRepository.existsByAuthorId(author.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Author already has a profile");
        }

        AuthorProfile profile = AuthorProfile.builder()
                .biography(req.biography())
                .website(req.website())
                .birthDate(req.birthDate())
                .awards(req.awards())
                .build();
        author.assignProfile(profile);
        return AuthorProfileResponse.from(profileRepository.save(profile));
    }

    public List<AuthorProfileResponse> getAll() {
        return profileRepository.findAllWithAuthor().stream().map(AuthorProfileResponse::from).toList();
    }

    public AuthorProfileResponse getById(Long id) {
        return AuthorProfileResponse.from(findOrThrow(id));
    }

    public AuthorProfileResponse getByAuthorId(Long authorId) {
        AuthorProfile profile = profileRepository.findByAuthorId(authorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found for author: " + authorId));
        return AuthorProfileResponse.from(profile);
    }

    @Transactional
    public AuthorProfileResponse update(Long id, AuthorProfileRequest req) {
        AuthorProfile profile = findOrThrow(id);
        if (!profile.getAuthor().getId().equals(req.authorId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot move profile to a different author");
        }
        profile.setBiography(req.biography());
        profile.setWebsite(req.website());
        profile.setBirthDate(req.birthDate());
        profile.setAwards(req.awards());
        return AuthorProfileResponse.from(profileRepository.save(profile));
    }

    @Transactional
    public void delete(Long id) {
        AuthorProfile profile = findOrThrow(id);
        if (profile.getAuthor() != null) {
            profile.getAuthor().assignProfile(null);
        }
        profileRepository.delete(profile);
    }

    private AuthorProfile findOrThrow(Long id) {
        return profileRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "AuthorProfile not found: " + id));
    }
}
