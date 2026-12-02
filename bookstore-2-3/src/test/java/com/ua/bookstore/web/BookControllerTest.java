package com.ua.bookstore.web;

import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.service.BookService;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Інтеграційний тест web-шару ({@link BookController} + {@link GlobalExceptionHandler}).
 */
@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Test
    void list_returnsBooks() throws Exception {
        when(bookService.findAll(null)).thenReturn(List.of(
                new BookCardDto(1L, "Кобзар", "Тарас Шевченко", new BigDecimal("250.00"), "/covers/kobzar.svg")));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Кобзар"))
                .andExpect(jsonPath("$[0].author").value("Тарас Шевченко"));
    }

    @Test
    void page_returnsPagedBooks() throws Exception {
        PageDto<BookCardDto> page = new PageDto<>(
                List.of(new BookCardDto(1L, "Кобзар", "Тарас Шевченко", new BigDecimal("250.00"), "/covers/kobzar.svg")),
                0, 5, 23, 5);
        when(bookService.findPage(any(), any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/books/page").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Кобзар"))
                .andExpect(jsonPath("$.totalElements").value(23))
                .andExpect(jsonPath("$.totalPages").value(5));
    }

    @Test
    void getOne_returnsBook() throws Exception {
        when(bookService.findById(1L)).thenReturn(new BookDetailDto(
                1L, "Кобзар", "Тарас Шевченко", new BigDecimal("250.00"),
                1840, "/covers/kobzar.svg", "Збірка поезій", "Поезія"));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Кобзар"))
                .andExpect(jsonPath("$.genre").value("Поезія"));
    }

    @Test
    void getOne_returns404WithErrorResponseWhenMissing() throws Exception {
        when(bookService.findById(999L)).thenThrow(new BookNotFoundException(999L));

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Книгу з id=999 не знайдено"));
    }

    @Test
    void create_returns201WhenValid() throws Exception {
        when(bookService.create(any())).thenReturn(new BookDetailDto(
                6L, "Нова книга", "Автор", new BigDecimal("199.00"),
                2024, "/covers/x.svg", "Опис", "Проза"));

        String json = """
                {
                  "title": "Нова книга",
                  "author": "Автор",
                  "price": 199.00,
                  "year": 2024,
                  "genre": "Проза",
                  "coverUrl": "/covers/x.svg",
                  "description": "Опис"
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.title").value("Нова книга"));
    }

    @Test
    void create_returns400WhenInvalid() throws Exception {
        String invalidJson = """
                {
                  "title": "",
                  "author": "",
                  "price": -10.00
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details.length()").value(3));
    }

    @Test
    void update_returns200WhenValid() throws Exception {
        when(bookService.update(eq(1L), any())).thenReturn(new BookDetailDto(
                1L, "Оновлена", "Автор", new BigDecimal("250.00"),
                2024, "/covers/x.svg", "Опис", "Проза"));

        String json = """
                {
                  "title": "Оновлена",
                  "author": "Автор",
                  "price": 250.00,
                  "year": 2024,
                  "genre": "Проза"
                }
                """;

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Оновлена"));
    }

    @Test
    void update_returns404WhenMissing() throws Exception {
        when(bookService.update(eq(999L), any())).thenThrow(new BookNotFoundException(999L));

        String json = """
                {
                  "title": "Оновлена",
                  "author": "Автор",
                  "price": 250.00
                }
                """;

        mockMvc.perform(put("/api/books/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void delete_returns204WhenExists() throws Exception {
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        doThrow(new BookNotFoundException(999L)).when(bookService).delete(999L);

        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
