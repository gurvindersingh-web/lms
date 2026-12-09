package LMS.example.managementsystem.repository;

import LMS.example.managementsystem.entity.AuthorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository for AuthorProfile CRUD operations.
 */
public interface AuthorProfileRepository extends JpaRepository<AuthorProfile, Long> {

    @Query("SELECT p FROM AuthorProfile p JOIN FETCH p.author")
    List<AuthorProfile> findAllWithAuthor();

    @Query("SELECT p FROM AuthorProfile p JOIN FETCH p.author WHERE p.id = :id")
    Optional<AuthorProfile> findByIdWithAuthor(@Param("id") Long id);

    @Query("SELECT p FROM AuthorProfile p JOIN FETCH p.author WHERE p.author.id = :authorId")
    Optional<AuthorProfile> findByAuthorId(@Param("authorId") Long authorId);

    boolean existsByAuthorId(Long authorId);
}
