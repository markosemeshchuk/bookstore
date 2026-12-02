package com.ua.bookstore.repository;

import com.ua.bookstore.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Контракт сховища книг (ПОРТ). Сервіс залежить від нього, а не від реалізації — DIP.
 */
public interface BookRepository {

    List<Book> findAll();

    Page<Book> findAll(Pageable pageable);

    Optional<Book> findById(Long id);

    List<Book> findByGenre(String genre);

    Book save(Book book);

    boolean deleteById(Long id);

    void deleteAll();
}
