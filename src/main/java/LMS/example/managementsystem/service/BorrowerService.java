package LMS.example.managementsystem.service;

import LMS.example.managementsystem.dto.LibraryDtos.BorrowerRequest;
import LMS.example.managementsystem.dto.LibraryDtos.BorrowerResponse;
import LMS.example.managementsystem.entity.Borrower;
import LMS.example.managementsystem.repository.BookRepository;
import LMS.example.managementsystem.repository.BorrowerRepository;
import LMS.example.managementsystem.repository.BorrowingRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BorrowerService {

    private final BorrowerRepository borrowerRepository;
    private final BookRepository bookRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;

    @Transactional
    public BorrowerResponse create(BorrowerRequest req) {
        Borrower borrower = Borrower.builder()
                .name(req.name().trim())
                .email(req.email().trim())
                .phone(req.phone())
                .membershipDate(req.membershipDate() != null ? req.membershipDate() : LocalDate.now())
                .build();
        return BorrowerResponse.from(borrowerRepository.save(borrower));
    }

    public List<BorrowerResponse> getAll() {
        return borrowerRepository.findAll().stream().map(BorrowerResponse::from).toList();
    }

    public BorrowerResponse getById(Long id) {
        return BorrowerResponse.from(findOrThrow(id));
    }

    @Transactional
    public BorrowerResponse update(Long id, BorrowerRequest req) {
        Borrower borrower = findOrThrow(id);
        borrower.setName(req.name().trim());
        borrower.setEmail(req.email().trim());
        borrower.setPhone(req.phone());
        if (req.membershipDate() != null) {
            borrower.setMembershipDate(req.membershipDate());
        }
        return BorrowerResponse.from(borrowerRepository.save(borrower));
    }

    @Transactional
    public void delete(Long id) {
        Borrower borrower = findOrThrow(id);
        if (borrowingRecordRepository.existsByBorrowerId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete borrower with borrowing records");
        }
        borrowerRepository.delete(borrower);
    }

    public List<BorrowerResponse> findByBookId(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + bookId);
        }
        return borrowerRepository.findBorrowersByBookId(bookId).stream().map(BorrowerResponse::from).toList();
    }

    private Borrower findOrThrow(Long id) {
        return borrowerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Borrower not found: " + id));
    }
}
