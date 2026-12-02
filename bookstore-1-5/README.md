# Книгарня — Spring Boot (заняття 1.4–1.5: тести та обробка помилок)

Стек: Spring Boot 3.4.x, Java 21, Maven (in-memory сховище, без БД).

## Запуск тестів

```bash
./mvnw test
```

## Покриті сценарії
- **Модульні тести (`BookServiceImplTest`)**: `findAll` (з жанром і без), `findById` (успіх і `BookNotFoundException`), `create`, `update` (успіх і `404`), `delete` (успіх і `404`). Репозиторій ізольовано через `Mockito.mock`.
- **Інтеграційні тести контролера (`BookControllerTest`, `@WebMvcTest` + `MockMvc`)**: усі 5 CRUD-ендпоінтів (`GET`, `GET /{id}`, `POST`, `PUT`, `DELETE`), а також структурований `ErrorResponse` для `404` (`BookNotFoundException`) і `400` (`MethodArgumentNotValidException` із масивом `details`).

## Непокриті сценарії та чому
- `InMemoryBookRepository` та `BookSeeder`: тестуються опосередковано під час запуску застосунку (`scripts/test-crud.ps1`), щоб тримати модульні тести сфокусованими на бізнес-логіці сервісу та HTTP-контракті контролера.
