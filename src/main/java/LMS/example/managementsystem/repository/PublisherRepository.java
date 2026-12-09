package LMS.example.managementsystem.repository;

import LMS.example.managementsystem.entity.Publisher;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for Publisher CRUD operations.
 */
public interface PublisherRepository extends JpaRepository<Publisher, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
