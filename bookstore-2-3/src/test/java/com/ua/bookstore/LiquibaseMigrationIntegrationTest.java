package com.ua.bookstore;

import com.ua.bookstore.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Перевіряє, що Liquibase накатив міграції на чисту базу PostgreSQL.
 */
@SpringBootTest
class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private BookRepository repository;

    @Test
    void liquibaseAppliedMigrationsAndSeededBooks() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM databasechangelog WHERE id LIKE '00%'", Integer.class);
        assertThat(count).isGreaterThanOrEqualTo(5);
        assertThat(repository.findAll().size()).isGreaterThanOrEqualTo(23);
    }
}
