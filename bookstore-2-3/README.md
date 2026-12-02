# Книгарня — Spring Boot (backend)

Проєкт виконано в межах завдань **1.1–2.3** (CRUD, тестування та обробка помилок, PostgreSQL + JPA, Liquibase-міграції, пагінація та сортування).  
Стек: **Spring Boot 3.4.x**, **Java 21**, **Maven**, **PostgreSQL 16**, **Liquibase**, **Testcontainers**.

## Запуск

1. Підняти PostgreSQL у Docker:
```bash
docker compose up -d
```

2. Запустити застосунок:
```bash
./mvnw spring-boot:run
```

> Для запуску в режимі без бази даних (in-memory) використовуйте профіль: `--spring.profiles.active=inmemory`.

Ендпоінти та приклади `curl` — у файлі [requests.md](requests.md).

## Ендпоінти

| Метод  | Шлях                                         | Опис                                          | Коди          |
|--------|----------------------------------------------|-----------------------------------------------|---------------|
| GET    | `/api/books?genre=...`                       | Список карток, фільтр за жанром               | 200           |
| GET    | `/api/books/page?page=&size=&sort=&genre=&author=&q=` | Пагінований і сортований перелік із фільтрами | 200           |
| GET    | `/api/books/discounted`                      | Книги зі знижкою (`price < 260`, SQL-view)    | 200           |
| GET    | `/api/books/count?genre=...`                 | Кількість книг за жанром (збережена функція)  | 200           |
| GET    | `/api/books/{id}`                            | Одна книга з деталями                         | 200 / 404     |
| POST   | `/api/books`                                 | Створити книгу (з валідацією `@Valid`)        | 201 / 400     |
| PUT    | `/api/books/{id}`                            | Оновити книгу (з валідацією `@Valid`)         | 200 / 400 / 404 |
| DELETE | `/api/books/{id}`                            | Видалити книгу                                | 204 / 404     |

## Структура

- `domain` — JPA-сутність `Book` (`@Entity`, `@Table(name = "books")`)
- `repository` — інтерфейс `BookRepository` (DIP), in-memory реалізація під `@Profile("inmemory")` та `repository/jpa` (`BookJpaRepository` + `JpaBookRepositoryAdapter` із `@Primary`)
- `config` — `BookSeeder` (наповнює лише якщо сховище порожнє)
- `service` — `BookService` + `BookServiceImpl` (`@Transactional`), маппер у `service/mapper`
- `web` — `BookController`, `GlobalExceptionHandler` (`@RestControllerAdvice`) та DTO (`BookCardDto`, `BookDetailDto`, `BookRequest`, `PageDto`, `ErrorResponse`)
- `exception` — `BookNotFoundException`
- `resources/db/changelog` — міграції Liquibase (`001-create-books.yaml`, `002-seed-books.yaml`, `003-seed-more-books.yaml`, `004-view-and-function.yaml`)

## Міграції Liquibase та контрольна сума (checksum)

Схему БД і початковий набір із 23 книг створює Liquibase (`ddl-auto: validate` у Hibernate лише перевіряє відповідність сутності таблиці).

**Що станеться, якщо змінити вже застосований `changeSet`:**  
Liquibase обчислює контрольну суму (MD5-хеш) для кожного `changeSet` і зберігає її в таблиці `databasechangelog`. Якщо відредагувати вже застосований файл (наприклад, `002-seed-books.yaml`), при наступному запуску Liquibase виявить невідповідність контрольної суми (`ValidationFailedException: ... checksum mismatch`) і **зупинить старт застосунку**.  
Тому вже застосовані міграції редагувати не можна — нові дані або зміни схеми додаються виключно окремим новим `changeSet` (як `003-seed-more-books.yaml`).

## Тестування

Запуск усіх тестів:
```bash
./mvnw test
```

### Покриті сценарії
- **Модульні тести (`BookServiceImplTest`)**: `findAll` (з жанром і без), `findById` (успіх і `BookNotFoundException`), `create`, `update` (успіх і `404`), `delete` (успіх і `404`), `findPage` (мапінг `Page` у `PageDto`). Репозиторій ізольовано через `Mockito.mock`.
- **Web-інтеграційні тести (`BookControllerTest`, `@WebMvcTest` + `MockMvc`)**: усі CRUD-ендпоінти та `/page`, перевірка структурованого `ErrorResponse` для `404` (`BookNotFoundException`) і `400` (`MethodArgumentNotValidException` із масивом `details`).
- **Інтеграційні тести з реальним PostgreSQL (`BookApiIntegrationTest`, `LiquibaseMigrationIntegrationTest`, Testcontainers)**: накатування міграцій Liquibase на чисту БД, збереження та читання даних, пагінація (`size=10` на 25 записах) і сортування (`sort=price,desc`), фільтрація за жанром, читання SQL-view `books_discounted` та виклик збереженої функції `count_books_by_genre`.

### Непокриті сценарії та чому
- **Граничні випадки `InMemoryBookRepository`**: використовується лише як резервний варіант під профілем `inmemory` для демонстрації DIP, основна логіка перевіряється через JPA + Testcontainers.
- **Продуктивність / навантаження пагінації на великих обсягах**: перевіряється функціональна коректність запитів і `countQuery`, а не бенчмарки навантаження.
