package com.ua.bookstore.web;

import com.ua.bookstore.AbstractIntegrationTest;
import com.ua.bookstore.domain.Book;
import com.ua.bookstore.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Автономні інтеграційні тести API проти реального PostgreSQL (Testcontainers).
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void crudLifecycle_persistsInPostgres() throws Exception {
        String json = """
                {
                  "title": "Тестова книга",
                  "author": "Тестовий автор",
                  "price": 215.00,
                  "year": 2024,
                  "genre": "Поезія",
                  "coverUrl": "/covers/kobzar.svg",
                  "description": "Опис"
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Тестова книга"));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Тестова книга"));
    }

    @Test
    void page_returnsPagedAndSortedResults() throws Exception {
        for (int i = 1; i <= 25; i++) {
            repository.save(new Book(null, "Книга " + i, "Автор " + (i % 3),
                    BigDecimal.valueOf(100 + i * 10L), 2000 + i,
                    "/covers/kobzar.svg", "Опис", i % 2 == 0 ? "Поезія" : "Проза"));
        }

        mockMvc.perform(get("/api/books/page")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].title").value("Книга 25"));

        mockMvc.perform(get("/api/books/page")
                        .param("genre", "Поезія")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(12));
    }

    @Test
    void viewAndFunction_workInPostgres() throws Exception {
        repository.save(new Book(null, "Дешева книга", "Автор",
                new BigDecimal("150.00"), 2020, "/covers/kobzar.svg", "Опис", "Поезія"));
        repository.save(new Book(null, "Дорога книга", "Автор",
                new BigDecimal("450.00"), 2020, "/covers/misto.svg", "Опис", "Роман"));

        mockMvc.perform(get("/api/books/discounted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Дешева книга"));

        mockMvc.perform(get("/api/books/count").param("genre", "Поезія"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1));
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        mockMvc.perform(delete("/api/books/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
