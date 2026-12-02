package com.ua.bookstore.web;

import com.ua.bookstore.service.BookService;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import com.ua.bookstore.web.dto.PageDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST API книг.
 *
 *   GET    /api/books?genre=...                     → список карток (фільтр за жанром необов'язковий)
 *   GET    /api/books/page?page=&size=&sort=&...    → пагінований список із фільтрами
 *   GET    /api/books/discounted                    → книги зі знижкою (SQL-view)
 *   GET    /api/books/count?genre=...               → кількість книг за жанром (збережена функція)
 *   GET    /api/books/{id}                          → одна книга з деталями
 *   POST   /api/books                               → створити (201 / 400)
 *   PUT    /api/books/{id}                          → оновити (200 / 400 / 404)
 *   DELETE /api/books/{id}                          → видалити (204 / 404)
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookCardDto> list(@RequestParam(required = false) String genre) {
        return bookService.findAll(genre);
    }

    @GetMapping("/page")
    public PageDto<BookCardDto> page(@RequestParam(required = false) String genre,
                                     @RequestParam(required = false) String author,
                                     @RequestParam(required = false) String q,
                                     Pageable pageable) {
        return bookService.findPage(genre, author, q, pageable);
    }

    @GetMapping("/discounted")
    public List<BookCardDto> discounted() {
        return bookService.findDiscounted();
    }

    @GetMapping("/count")
    public Map<String, Object> countByGenre(@RequestParam String genre) {
        return Map.of("genre", genre, "count", bookService.countByGenre(genre));
    }

    @GetMapping("/{id}")
    public BookDetailDto getOne(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDetailDto create(@Valid @RequestBody BookRequest request) {
        return bookService.create(request);
    }

    @PutMapping("/{id}")
    public BookDetailDto update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
