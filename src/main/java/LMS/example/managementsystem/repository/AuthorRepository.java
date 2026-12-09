package LMS.example.managementsystem.repository;

import LMS.example.managementsystem.dto.AuthorBookCount;
import LMS.example.managementsystem.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    @Query("SELECT DISTINCT a FROM Author a LEFT JOIN FETCH a.profile")
    List<Author> findAllWithProfile();

    @Query("SELECT a FROM Author a LEFT JOIN FETCH a.profile WHERE a.id = :id")
    Optional<Author> findByIdWithProfile(Long id);

    // Query #6: Count books per author (LEFT JOIN keeps authors with 0 books)
    @Query("""
        SELECT new LMS.example.managementsystem.dto.AuthorBookCount(a.id, a.name, COUNT(b))
        FROM Author a LEFT JOIN a.books b
        GROUP BY a.id, a.name
        ORDER BY a.name ASC
    """)
    List<AuthorBookCount> countBooksPerAuthor();

    // Query #10: Find authors with no books
    @Query("SELECT DISTINCT a FROM Author a LEFT JOIN FETCH a.profile WHERE a.books IS EMPTY")
    List<Author> findAuthorsWithNoBooks();
}
