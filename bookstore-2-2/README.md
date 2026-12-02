# Книгарня — Spring Boot (заняття 2.2: Liquibase та пагінація)

Схему БД і початкові дані (23 книги у двох окремих changeSet) створює **Liquibase**, `ddl-auto: validate`.  
Додано пагінований та сортований перелік `GET /api/books/page?page=&size=&sort=` із вузьким `PageDto`.

## Запуск

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Міграції Liquibase та контрольна сума (checksum)

Liquibase зберігає MD5-хеш кожного застосованого `changeSet` у таблиці `databasechangelog`. Якщо змінити вже застосований файл (наприклад, `002-seed-books.yaml`), при наступному запуску виникне помилка невідповідності контрольної суми (`checksum mismatch`) і застосунок не стартує. Тому нові записи додаються окремим `changeSet` (`003-seed-more-books.yaml`).

## Тести

```bash
./mvnw test
```
