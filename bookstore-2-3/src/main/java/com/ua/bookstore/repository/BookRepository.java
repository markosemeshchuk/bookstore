package com.ua.bookstore.repository;

import com.ua.bookstore.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Контракт сховища книг (ПОРТ). Сервіс залежить від нього, а не від реалізації — DIP.
 */
public interface BookRepository {

    List<Book> findAll();

    Optional<Book> findById(Long id);

    List<Book> findByGenre(String genre);

    Page<Book> searchPage(String genre, String author, String q, Pageable pageable);

    Book save(Book book);

    boolean deleteById(Long id);

    void deleteAll();

    /** Рядок із SQL-view {@code books_discounted}. */
    record DiscountedBookRow(Long id, String title, String author, BigDecimal price, String coverUrl) {}

    List<DiscountedBookRow> findDiscounted();

    long countByGenreFunction(String genre);
}
