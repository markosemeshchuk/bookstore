package com.ua.bookstore.repository.jpa;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.repository.BookRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Адаптер доменного {@link BookRepository} поверх Spring Data JPA (DIP).
 */
@Repository
@Primary
public class JpaBookRepositoryAdapter implements BookRepository {

    private final BookJpaRepository jpa;

    public JpaBookRepositoryAdapter(BookJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Book> findAll() {
        return jpa.findAll();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public List<Book> findByGenre(String genre) {
        return jpa.findByGenreIgnoreCase(genre);
    }

    @Override
    public Page<Book> searchPage(String genre, String author, String q, Pageable pageable) {
        return jpa.searchPage(likePattern(genre), likePattern(author), likePattern(q), pageable);
    }

    @Override
    public Book save(Book book) {
        return jpa.save(book);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }

    @Override
    public void deleteAll() {
        jpa.deleteAll();
    }

    @Override
    public List<DiscountedBookRow> findDiscounted() {
        return jpa.findDiscountedView().stream()
                .map(r -> new DiscountedBookRow(
                        ((Number) r[0]).longValue(),
                        (String) r[1],
                        (String) r[2],
                        (BigDecimal) r[3],
                        (String) r[4]))
                .toList();
    }

    @Override
    public long countByGenreFunction(String genre) {
        return jpa.countByGenreFunction(genre);
    }

    private static String likePattern(String value) {
        return value == null ? null : "%" + value.toLowerCase() + "%";
    }
}
