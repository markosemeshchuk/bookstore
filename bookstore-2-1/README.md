# Книгарня — Spring Boot (заняття 2.1: PostgreSQL + JPA)

Сутність `Book` перенесено з пам'яті у PostgreSQL через Spring Data JPA (`BookJpaRepository` + адаптер `JpaBookRepositoryAdapter` із збереженням DIP).  
In-memory реалізацію залишено під `@Profile("inmemory")`.

## Запуск

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Тести

```bash
./mvnw test
```
- `BookServiceImplTest` — модульні тести сервісу (Mockito)
- `BookControllerTest` — `@WebMvcTest` + `MockMvc`
- `BookApiIntegrationTest` — інтеграційні тести проти PostgreSQL у Testcontainers (`postgres:16-alpine`)
