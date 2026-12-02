package com.ua.bookstore.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Вхідний DTO для створення та оновлення книги.
 * Без id: його призначає сервер (на створенні) або бере з URL (на оновленні).
 */
public record BookRequest(
        @NotBlank(message = "назва обов'язкова") String title,
        @NotBlank(message = "автор обов'язковий") String author,
        @NotNull(message = "ціна обов'язкова")
        @Positive(message = "ціна має бути додатною") BigDecimal price,
        @Min(value = 1, message = "рік видання має бути додатним") Integer year,
        String genre,
        String coverUrl,
        String description
) {
}
