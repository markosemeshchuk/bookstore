package com.ua.bookstore.exception;

/**
 * Кидаємо, коли книгу за id не знайдено. Відповідь 404 формує {@code GlobalExceptionHandler}.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Книгу з id=" + id + " не знайдено");
    }
}
