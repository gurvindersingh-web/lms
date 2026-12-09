package LMS.example.managementsystem.service;

import LMS.example.managementsystem.dto.LibraryDtos.PublisherRequest;
import LMS.example.managementsystem.dto.LibraryDtos.PublisherResponse;
import LMS.example.managementsystem.entity.Publisher;
import LMS.example.managementsystem.repository.BookRepository;
import LMS.example.managementsystem.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublisherService {

    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;

    @Transactional
    public PublisherResponse create(PublisherRequest req) {
        Publisher publisher = Publisher.builder()
                .name(req.name().trim())
                .address(req.address())
                .country(req.country())
                .contactEmail(req.contactEmail())
                .build();
        return PublisherResponse.from(publisherRepository.save(publisher));
    }

    public List<PublisherResponse> getAll() {
        return publisherRepository.findAll().stream().map(PublisherResponse::from).toList();
    }

    public PublisherResponse getById(Long id) {
        return PublisherResponse.from(findOrThrow(id));
    }

    @Transactional
    public PublisherResponse update(Long id, PublisherRequest req) {
        Publisher publisher = findOrThrow(id);
        publisher.setName(req.name().trim());
        publisher.setAddress(req.address());
        publisher.setCountry(req.country());
        publisher.setContactEmail(req.contactEmail());
        return PublisherResponse.from(publisherRepository.save(publisher));
    }

    @Transactional
    public void delete(Long id) {
        Publisher publisher = findOrThrow(id);
        if (bookRepository.existsByPublisherId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete publisher with existing books");
        }
        publisherRepository.delete(publisher);
    }

    private Publisher findOrThrow(Long id) {
        return publisherRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Publisher not found: " + id));
    }
}
