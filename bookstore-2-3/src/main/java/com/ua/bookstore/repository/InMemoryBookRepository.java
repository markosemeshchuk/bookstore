package com.ua.bookstore.repository;

import com.ua.bookstore.domain.Book;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory реалізація {@link BookRepository} (активується під профілем {@code inmemory}).
 */
@Repository
@Profile("inmemory")
public class InMemoryBookRepository implements BookRepository {

    private final Map<Long, Book> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Book> findByGenre(String genre) {
        return storage.values().stream()
                .filter(b -> genre.equalsIgnoreCase(b.getGenre()))
                .toList();
    }

    @Override
    public Page<Book> searchPage(String genre, String author, String q, Pageable pageable) {
        String genreLower = genre == null ? null : genre.toLowerCase();
        String authorLower = author == null ? null : author.toLowerCase();
        String qLower = q == null ? null : q.toLowerCase();

        Comparator<Book> comparator = Comparator.comparing(Book::getId);
        if (pageable.getSort().isSorted()) {
            Sort.Order order = pageable.getSort().iterator().next();
            Comparator<Book> fieldComp = switch (order.getProperty()) {
                case "title" -> Comparator.comparing(Book::getTitle, Comparator.nullsLast(String::compareToIgnoreCase));
                case "author" -> Comparator.comparing(Book::getAuthor, Comparator.nullsLast(String::compareToIgnoreCase));
                case "price" -> Comparator.comparing(Book::getPrice, Comparator.nullsLast(Comparator.naturalOrder()));
                case "year" -> Comparator.comparing(Book::getYear, Comparator.nullsLast(Comparator.naturalOrder()));
                default -> Comparator.comparing(Book::getId);
            };
            comparator = order.isDescending() ? fieldComp.reversed() : fieldComp;
        }

        List<Book> filtered = storage.values().stream()
                .filter(b -> genreLower == null || (b.getGenre() != null && b.getGenre().toLowerCase().contains(genreLower)))
                .filter(b -> authorLower == null || (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(authorLower)))
                .filter(b -> qLower == null || (b.getTitle() != null && b.getTitle().toLowerCase().contains(qLower)))
                .sorted(comparator)
                .toList();

        int from = (int) Math.min(pageable.getOffset(), filtered.size());
        int to = Math.min(from + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(from, to), pageable, filtered.size());
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(sequence.incrementAndGet());
        }
        storage.put(book.getId(), book);
        return book;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        storage.clear();
    }

    @Override
    public List<DiscountedBookRow> findDiscounted() {
        throw new UnsupportedOperationException("SQL-view доступний лише на PostgreSQL");
    }

    @Override
    public long countByGenreFunction(String genre) {
        throw new UnsupportedOperationException("Збережена функція доступна лише на PostgreSQL");
    }
}
