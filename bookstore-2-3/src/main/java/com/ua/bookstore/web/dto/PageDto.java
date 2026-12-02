package com.ua.bookstore.web.dto;

import java.util.List;

/**
 * Вузький контракт сторінки результатів для відповіді API (пагінація).
 */
public record PageDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
