package com.ua.bookstore.service;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.service.mapper.BookMapper;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import com.ua.bookstore.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульний тест {@link BookServiceImpl} з ізольованим {@link BookRepository} (Mockito).
 */
class BookServiceImplTest {

    private final BookRepository repository = mock(BookRepository.class);
    private final BookMapper mapper = new BookMapper();
    private final BookService service = new BookServiceImpl(repository, mapper);

    @Test
    void findAll_withoutGenre_returnsAllBooks() {
        Book book = sampleBook(1L, "Кобзар", "Поезія");
        when(repository.findAll()).thenReturn(List.of(book));

        List<BookCardDto> result = service.findAll(null);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().title()).isEqualTo("Кобзар");
        verify(repository).findAll();
    }

    @Test
    void findAll_withGenre_delegatesToFindByGenre() {
        Book book = sampleBook(1L, "Кобзар", "Поезія");
        when(repository.findByGenre("Поезія")).thenReturn(List.of(book));

        List<BookCardDto> result = service.findAll("Поезія");

        assertThat(result).hasSize(1);
        verify(repository).findByGenre("Поезія");
    }

    @Test
    void findById_returnsBook() {
        Book book = sampleBook(1L, "Кобзар", "Поезія");
        when(repository.findById(1L)).thenReturn(Optional.of(book));

        BookDetailDto dto = service.findById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("Кобзар");
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void create_savesAndReturnsWithAssignedId() {
        BookRequest request = new BookRequest("Нова книга", "Автор",
                new BigDecimal("199.00"), 2024, "Проза", "/covers/x.svg", "Опис");
        Book saved = new Book(10L, "Нова книга", "Автор",
                new BigDecimal("199.00"), 2024, "/covers/x.svg", "Опис", "Проза");
        when(repository.save(any(Book.class))).thenReturn(saved);

        BookDetailDto created = service.create(request);

        assertThat(created.id()).isEqualTo(10L);
        assertThat(created.title()).isEqualTo("Нова книга");
        verify(repository).save(any(Book.class));
    }

    @Test
    void update_updatesExistingBook() {
        Book existing = sampleBook(1L, "Кобзар", "Поезія");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        Book updated = sampleBook(1L, "Кобзар (оновлений)", "Поезія");
        when(repository.save(any(Book.class))).thenReturn(updated);

        BookRequest request = new BookRequest("Кобзар (оновлений)", "Тарас Шевченко",
                new BigDecimal("270.00"), 1840, "Поезія", "/covers/kobzar.svg", "Опис");
        BookDetailDto result = service.update(1L, request);

        assertThat(result.title()).isEqualTo("Кобзар (оновлений)");
        verify(repository).save(any(Book.class));
    }

    @Test
    void update_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        BookRequest request = new BookRequest("Назва", "Автор",
                new BigDecimal("100.00"), 2024, "Проза", null, null);

        assertThatThrownBy(() -> service.update(999L, request))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void delete_deletesExistingBook() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_throwsWhenNotFound() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void findPage_mapsPageToPageDto() {
        Pageable pageable = PageRequest.of(0, 2);
        List<Book> books = List.of(sampleBook(1L, "Кобзар", "Поезія"), sampleBook(2L, "Енеїда", "Поезія"));
        when(repository.searchPage(eq("Поезія"), eq(null), eq(null), eq(pageable)))
                .thenReturn(new PageImpl<>(books, pageable, 5));

        PageDto<BookCardDto> page = service.findPage("Поезія", "  ", "", pageable);

        assertThat(page.content()).hasSize(2);
        assertThat(page.page()).isEqualTo(0);
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    private static Book sampleBook(Long id, String title, String genre) {
        return new Book(id, title, "Тарас Шевченко", new BigDecimal("250.00"),
                1840, "/covers/kobzar.svg", "Опис", genre);
    }
}
