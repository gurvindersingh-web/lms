package LMS.example.managementsystem.dto;

import LMS.example.managementsystem.entity.Author;
import LMS.example.managementsystem.entity.AuthorProfile;
import LMS.example.managementsystem.entity.Book;
import LMS.example.managementsystem.entity.Borrower;
import LMS.example.managementsystem.entity.BorrowingRecord;
import LMS.example.managementsystem.entity.Publisher;
import LMS.example.managementsystem.enums.BorrowingStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

/**
 * All compact Request and Response DTOs grouped in one file as Java 17 records.
 */
public final class LibraryDtos {

    private LibraryDtos() {}

    // --- Requests ---

    public record AuthorRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            String nationality
    ) {}

    public record AuthorProfileRequest(
            @NotNull Long authorId,
            String biography,
            String website,
            @Past LocalDate birthDate,
            String awards
    ) {}

    public record PublisherRequest(
            @NotBlank String name,
            String address,
            String country,
            @Email String contactEmail
    ) {}

    public record BookRequest(
            @NotBlank String title,
            @NotBlank String isbn,
            Integer publicationYear,
            @NotNull @Min(1) Integer totalCopies,
            @Min(0) Integer availableCopies,
            @NotNull Long authorId,
            @NotNull Long publisherId
    ) {}

    public record BorrowerRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            String phone,
            LocalDate membershipDate
    ) {}

    public record BorrowingRequest(
            @NotNull Long borrowerId,
            @NotNull Long bookId,
            LocalDate borrowDate,
            LocalDate returnDate,
            BorrowingStatus status
    ) {}

    // --- Responses ---

    public record AuthorProfileResponse(
            Long id, String biography, String website, LocalDate birthDate,
            String awards, Long authorId, String authorName
    ) {
        public static AuthorProfileResponse from(AuthorProfile p) {
            return new AuthorProfileResponse(
                    p.getId(), p.getBiography(), p.getWebsite(), p.getBirthDate(),
                    p.getAwards(),
                    p.getAuthor() != null ? p.getAuthor().getId() : null,
                    p.getAuthor() != null ? p.getAuthor().getName() : null
            );
        }
    }

    public record AuthorResponse(
            Long id, String name, String email, String nationality, AuthorProfileResponse profile
    ) {
        public static AuthorResponse from(Author a) {
            return new AuthorResponse(
                    a.getId(), a.getName(), a.getEmail(), a.getNationality(),
                    a.getProfile() != null ? AuthorProfileResponse.from(a.getProfile()) : null
            );
        }
    }

    public record PublisherResponse(
            Long id, String name, String address, String country, String contactEmail
    ) {
        public static PublisherResponse from(Publisher p) {
            return new PublisherResponse(p.getId(), p.getName(), p.getAddress(), p.getCountry(), p.getContactEmail());
        }
    }

    public record BookResponse(
            Long id, String title, String isbn, Integer publicationYear,
            Integer totalCopies, Integer availableCopies,
            Long authorId, String authorName, Long publisherId, String publisherName
    ) {
        public static BookResponse from(Book b) {
            return new BookResponse(
                    b.getId(), b.getTitle(), b.getIsbn(), b.getPublicationYear(),
                    b.getTotalCopies(), b.getAvailableCopies(),
                    b.getAuthor() != null ? b.getAuthor().getId() : null,
                    b.getAuthor() != null ? b.getAuthor().getName() : null,
                    b.getPublisher() != null ? b.getPublisher().getId() : null,
                    b.getPublisher() != null ? b.getPublisher().getName() : null
            );
        }
    }

    public record BorrowerResponse(
            Long id, String name, String email, String phone, LocalDate membershipDate
    ) {
        public static BorrowerResponse from(Borrower bw) {
            return new BorrowerResponse(bw.getId(), bw.getName(), bw.getEmail(), bw.getPhone(), bw.getMembershipDate());
        }
    }

    public record BorrowingResponse(
            Long id, Long borrowerId, String borrowerName, Long bookId, String bookTitle,
            String bookIsbn, LocalDate borrowDate, LocalDate returnDate, BorrowingStatus status
    ) {
        public static BorrowingResponse from(BorrowingRecord r) {
            return new BorrowingResponse(
                    r.getId(),
                    r.getBorrower() != null ? r.getBorrower().getId() : null,
                    r.getBorrower() != null ? r.getBorrower().getName() : null,
                    r.getBook() != null ? r.getBook().getId() : null,
                    r.getBook() != null ? r.getBook().getTitle() : null,
                    r.getBook() != null ? r.getBook().getIsbn() : null,
                    r.getBorrowDate(), r.getReturnDate(), r.getStatus()
            );
        }
    }
}
