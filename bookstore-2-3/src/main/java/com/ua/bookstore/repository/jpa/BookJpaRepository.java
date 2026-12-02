package com.ua.bookstore.repository.jpa;

import com.ua.bookstore.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA репозиторій для {@link Book}.
 */
public interface BookJpaRepository extends JpaRepository<Book, Long> {

    List<Book> findByGenreIgnoreCase(String genre);

    @Query(value = """
            SELECT b FROM Book b
            WHERE (:genrePattern IS NULL OR LOWER(b.genre) LIKE CAST(:genrePattern AS string))
              AND (:authorPattern IS NULL OR LOWER(b.author) LIKE CAST(:authorPattern AS string))
              AND (:qPattern IS NULL OR LOWER(b.title) LIKE CAST(:qPattern AS string))
            """,
            countQuery = """
            SELECT count(b) FROM Book b
            WHERE (:genrePattern IS NULL OR LOWER(b.genre) LIKE CAST(:genrePattern AS string))
              AND (:authorPattern IS NULL OR LOWER(b.author) LIKE CAST(:authorPattern AS string))
              AND (:qPattern IS NULL OR LOWER(b.title) LIKE CAST(:qPattern AS string))
            """)
    Page<Book> searchPage(@Param("genrePattern") String genrePattern,
                          @Param("authorPattern") String authorPattern,
                          @Param("qPattern") String qPattern,
                          Pageable pageable);

    @Query(value = "SELECT id, title, author, price, cover_url FROM books_discounted ORDER BY price",
            nativeQuery = true)
    List<Object[]> findDiscountedView();

    @Query(value = "SELECT count_books_by_genre(:genre)", nativeQuery = true)
    long countByGenreFunction(@Param("genre") String genre);
}
