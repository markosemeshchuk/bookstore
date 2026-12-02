package com.ua.bookstore.service;

import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import com.ua.bookstore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Контракт сервісу книг (бізнес-логіка).
 */
public interface BookService {

    /** Список карток; genre = null або порожній рядок — усі книги. */
    List<BookCardDto> findAll(String genre);

    /** Пагінований перелік із фільтрами за жанром, автором, назвою та сортуванням. */
    PageDto<BookCardDto> findPage(String genre, String author, String q, Pageable pageable);

    /** Книги зі знижкою (SQL-view {@code books_discounted}). */
    List<BookCardDto> findDiscounted();

    /** Кількість книг за жанром (збережена функція {@code count_books_by_genre}). */
    long countByGenre(String genre);

    BookDetailDto findById(Long id);

    BookDetailDto create(BookRequest request);

    BookDetailDto update(Long id, BookRequest request);

    void delete(Long id);
}
