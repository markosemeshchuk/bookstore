# Приклади запитів — книгарня

Бек має бути запущений (`docker compose up -d`, далі `./mvnw spring-boot:run`, порт 8080).

У PowerShell використовуйте `curl.exe`, а не `curl` (це псевдонім іншої команди).

---

## 1. Перелік книг (картки)

```bash
curl.exe http://localhost:8080/api/books
```

## 2. Фільтр за жанром

```bash
curl.exe "http://localhost:8080/api/books?genre=Поезія"
```

## 3. Пагінація та сортування (дві сторінки)

Перша сторінка (`page=0`, по 5 книг, сортування за спаданням ціни):
```bash
curl.exe "http://localhost:8080/api/books/page?page=0&size=5&sort=price,desc"
```

Друга сторінка (`page=1`, по 5 книг, сортування за спаданням ціни):
```bash
curl.exe "http://localhost:8080/api/books/page?page=1&size=5&sort=price,desc"
```

Фільтр за автором або жанром із пагінацією:
```bash
curl.exe "http://localhost:8080/api/books/page?genre=Поезія&page=0&size=3&sort=title,asc"
curl.exe "http://localhost:8080/api/books/page?author=Франко&page=0&size=5"
```

## 4. SQL-view та збережена функція

Книги зі знижкою (`price < 260`, читання SQL-view `books_discounted`):
```bash
curl.exe http://localhost:8080/api/books/discounted
```

Підрахунок книг за жанром (збережена функція `count_books_by_genre`):
```bash
curl.exe "http://localhost:8080/api/books/count?genre=Поезія"
```

## 5. Одна книга з деталями

```bash
curl.exe http://localhost:8080/api/books/1
```

## 6. Створити книгу → 201

```bash
curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"title\":\"Нова книга\",\"author\":\"Автор\",\"price\":199.00,\"year\":2024,\"genre\":\"Проза\",\"coverUrl\":\"/covers/kobzar.svg\",\"description\":\"Опис\"}"
```

## 7. Помилка валідації → 400 (`ErrorResponse`)

```bash
curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"title\":\"\",\"author\":\"\",\"price\":-10}"
```

Очікувано: `HTTP/1.1 400` і JSON зі структурою `{ "status": 400, "error": "Bad Request", "message": "...", "details": [...] }`.

## 8. Оновити книгу → 200 / 404

```bash
curl.exe -i -X PUT http://localhost:8080/api/books/1 -H "Content-Type: application/json" -d "{\"title\":\"Оновлена\",\"author\":\"Автор\",\"price\":250.00,\"year\":2024,\"genre\":\"Проза\",\"coverUrl\":\"/covers/kobzar.svg\",\"description\":\"Опис\"}"
```

## 9. Видалити книгу → 204 / 404

```bash
curl.exe -i -X DELETE http://localhost:8080/api/books/2
```

## 10. Перевірка 404 для неіснуючого id

```bash
curl.exe -i http://localhost:8080/api/books/999
curl.exe -i -X DELETE http://localhost:8080/api/books/999
```
