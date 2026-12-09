package LMS.example.managementsystem.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a book author.
 * Relationships:
 * - Bidirectional OneToOne with AuthorProfile (Author is the inverse side).
 * - Bidirectional OneToMany with Book (Book owns the foreign key author_id).
 */
@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"profile", "books"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 80)
    private String nationality;

    /**
     * Inverse side of the bidirectional OneToOne relationship.
     * mappedBy = "author" means the foreign key column lives in the author_profiles table.
     */
    @OneToOne(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private AuthorProfile profile;

    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Book> books = new ArrayList<>();

    /**
     * Helper method that keeps both sides of the Author <-> AuthorProfile link in sync.
     */
    public void assignProfile(AuthorProfile newProfile) {
        if (this.profile != null) {
            this.profile.setAuthor(null);
        }
        this.profile = newProfile;
        if (newProfile != null) {
            newProfile.setAuthor(this);
        }
    }
}
