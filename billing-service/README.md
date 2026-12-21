# Billing Service

REST-сервис для управления абонентами и лицевыми счетами (создание абонента с автоматическим открытием счёта, проверка баланса и пополнение счёта).

## Технологический стек

* **Java 25**
* **Spring Boot 4** (Spring Web, Spring JDBC / `JdbcClient`, Jakarta Validation)
* **PostgreSQL**
* **Flyway** — версионирование и миграции схемы БД
* **Maven** (Maven Wrapper)
* **Docker & Docker Compose**

---

## Быстрый запуск (одной командой)

Для запуска не требуются локально установленные JDK и Maven — сборка происходит внутри multi-stage `Dockerfile`.

### Требования
* Установленный **Docker** (с поддержкой `docker compose`)

### Запуск
1. Клонируйте репозиторий и перейдите в корневую директорию:
   ```bash
   git clone <URL_вашего_репозитория>
   cd billing-service
   ```
2. Соберите и запустите контейнеры приложения и базы данных:
   ```bash
   docker compose up --build -d
   ```

Сервис станет доступен по адресу `http://localhost:8080`, а миграции Flyway применятся автоматически при старте приложения.

### Остановка
* Остановить контейнеры (с сохранением данных в БД):
  ```bash
  docker compose down
  ```
* Остановить контейнеры и полностью очистить данные БД (volume):
  ```bash
  docker compose down -v
  ```

---

## Локальный запуск для разработки (из IDE)

Если вы хотите запускать приложение напрямую из IntelliJ IDEA с подключением к базе в Docker:

1. Запустите только контейнер PostgreSQL (внешний порт `5433`):
   ```bash
   docker compose up -d postgres
   ```
2. Запустите класс `com.zemtsov.billing_service.BillingServiceApplication` из IDE.

---

## REST API

Базовый путь: `/api/v1/subscribers`

| Метод | Эндпоинт | Описание | Успешный статус |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/subscribers` | Создать абонента и лицевой счёт с нулевым балансом | `201 Created` |
| `GET` | `/api/v1/subscribers/{subscriberId}/balance` | Получить данные абонента и текущий баланс | `200 OK` |
| `PUT` | `/api/v1/subscribers/{subscriberId}/top-up` | Пополнить баланс лицевого счёта | `200 OK` |

### Примеры запросов

#### 1. Создание абонента
```bash
curl -X POST http://localhost:8080/api/v1/subscribers \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Иван Иванов",
    "phone": "+79991234567"
  }'
```

#### 2. Пополнение баланса
```bash
curl -X PUT http://localhost:8080/api/v1/subscribers/1/top-up \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 500.50
  }'
```

#### 3. Получение баланса
```bash
curl http://localhost:8080/api/v1/subscribers/1/balance
```

### Коды ошибок (RFC 9457 `ProblemDetail`)
* `400 Bad Request` — ошибка валидации входных данных (пустое имя, неверный формат телефона, неположительная сумма пополнения).
* `404 Not Found` — абонент с указанным `subscriberId` не найден.
* `409 Conflict` — абонент с таким номером телефона уже зарегистрирован.
