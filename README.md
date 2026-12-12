# Media Portal — Backend Content Management System

REST API сервис для управления контентом медиа-портала
(статьи, видео, подкасты и эпизоды) с системой вложенных
комментариев на базе гибридной архитектуры БД (PostgreSQL + MongoDB).

## Стек технологий

- **Java 21**, **Spring Boot 4** (Web MVC, Data JPA, Data MongoDB, Validation)
- **PostgreSQL 17**, **Flyway** (версионирование и миграции реляционной схемы БД)
- **MongoDB 7** (хранение древовидных комментариев с произвольными метаданными)
- **JUnit 5**, **Mockito**, **MockMvc**, **Testcontainers** (PostgreSQL + MongoDB)
- **Docker**, **Docker Compose** (multi-stage сборка)
- **Swagger / OpenAPI 3** (`springdoc-openapi`)

## Архитектура

Проект использует гибридный подход к хранению данных:

- **PostgreSQL** — хранение структурированного контента:
  статей, видео, подкастов и эпизодов.
- **MongoDB** — хранение комментариев, многоуровневых
  деревьев ответов и произвольных метаданных.
- **Flyway** — управление версиями реляционной схемы БД.
- **REST API** — единый интерфейс взаимодействия с контентом
  и комментариями.

При удалении контента предусмотрена каскадная очистка
связанных комментариев.

## Требования к окружению

| Компонент | Docker Compose | Локальный запуск | Тесты |
|---|---|---|---|
| Docker | Да | Нет | Да |
| Docker Compose | Да | Нет | Нет |
| JDK 21 | Нет | Да | Да |
| PostgreSQL 17 | В контейнере | Да | Testcontainers |
| MongoDB 7 | В контейнере | Да | Testcontainers |

Отдельная установка Gradle не требуется:
используется Gradle Wrapper.

## Запуск проекта через Docker Compose

Рекомендуемый способ запуска приложения.

### 1. Клонирование репозитория

```bash
git clone https://github.com/trond1n/java-hw-urfu-2.git
cd java-hw-urfu-2
```

### 2. Запуск приложения

Запустите PostgreSQL, MongoDB и приложение одной командой:

```bash
docker compose up --build -d
```

### 3. Проверка доступности

| Ресурс | Адрес |
|---|---|
| REST API | [localhost:8080](http://localhost:8080) |
| Swagger UI | [localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |

### 4. Остановка приложения

Остановка контейнеров с сохранением данных:

```bash
docker compose down
```

Остановка контейнеров с полной очисткой данных:

```bash
docker compose down -v
```

> **Внимание:** параметр `-v` удаляет связанные Docker volumes,
> включая сохранённые в них данные PostgreSQL и MongoDB.

## Локальный запуск (без Docker для приложения)

### 1. Подготовка баз данных

Поднимите локально:

- PostgreSQL 17 — порт `5432`, база данных `media_portal`.
- MongoDB 7 — порт `27017`.

Адрес PostgreSQL зависит от того, где запущены приложение и база данных.

| Приложение | PostgreSQL | Адрес для подключения |
|---|---|---|
| На компьютере | На компьютере | `localhost:5432` |
| На компьютере | В Docker Compose | `localhost:5433` |
| В Docker Compose | В Docker Compose | `postgres:5432` |

Чтобы запустить только базы в Docker, выполните `docker compose up -d postgres mongodb`.
Перед локальным запуском приложения задайте `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/media_portal`.
При запуске всего проекта через Compose адрес уже задан в `docker-compose.yml`.

### 2. Настройка окружения

При необходимости переопределите переменные окружения:

| Переменная | Назначение |
|---|---|
| `SPRING_DATASOURCE_URL` | URL подключения к PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | Имя пользователя PostgreSQL |
| `SPRING_DATASOURCE_PASSWORD` | Пароль пользователя PostgreSQL |
| `SPRING_MONGODB_URI` | URI подключения к MongoDB |

Значения по умолчанию заданы в файле:

[`src/main/resources/application.properties`](src/main/resources/application.properties)

### 3. Запуск приложения

```bash
./gradlew bootRun
```

## Запуск тестов

Для выполнения модульных и сквозных интеграционных тестов:

```bash
./gradlew test
```

> Для выполнения интеграционных тестов необходимо запустить Docker.
> Testcontainers автоматически поднимает экземпляры PostgreSQL и MongoDB.

## Основные API-эндпоинты

### Статьи

| Метод | Эндпоинт | Описание |
|---|---|---|
| `GET` | `/api/v1/articles` | Получение списка статей |
| `POST` | `/api/v1/articles` | Создание статьи |
| `GET` | `/api/v1/articles/{id}` | Получение статьи |
| `PUT` | `/api/v1/articles/{id}` | Обновление статьи |
| `DELETE` | `/api/v1/articles/{id}` | Удаление статьи |

### Видео

| Метод | Эндпоинт | Описание |
|---|---|---|
| `GET` | `/api/v1/videos` | Получение списка видео |
| `POST` | `/api/v1/videos` | Создание видео |
| `GET` | `/api/v1/videos/{id}` | Получение видео |
| `PUT` | `/api/v1/videos/{id}` | Обновление видео |
| `DELETE` | `/api/v1/videos/{id}` | Удаление видео |

### Подкасты и эпизоды

| Метод | Эндпоинт | Описание |
|---|---|---|
| `GET` | `/api/v1/podcasts` | Получение списка подкастов |
| `POST` | `/api/v1/podcasts` | Создание подкаста |
| `GET` | `/api/v1/podcasts/{id}` | Получение подкаста |
| `PUT` | `/api/v1/podcasts/{id}` | Обновление подкаста |
| `DELETE` | `/api/v1/podcasts/{id}` | Удаление подкаста |
| `POST` | `/api/v1/podcasts/{id}/episodes` | Добавление эпизода |

Эпизоды в ответах отсортированы по номеру. `PUT` заменяет весь список: номера старых
эпизодов можно использовать повторно, а пустой или отсутствующий список удаляет все эпизоды.
Элемент `null` внутри списка эпизодов при создании или обновлении возвращает `400 Bad Request`.
Повтор номера в запросе на создание или обновление подкаста, а также добавление эпизода
с уже занятым номером возвращают `409 Conflict`.

### Комментарии и ответы (MongoDB)

| Метод | Эндпоинт | Описание |
|---|---|---|
| `GET` | `/api/v1/comments` | Получение комментариев |
| `POST` | `/api/v1/comments` | Создание корневого комментария |
| `POST` | `/api/v1/comments/{commentId}/replies` | Добавление ответа первого уровня |
| `POST` | `/api/v1/comments/{commentId}/replies?parentReplyId={replyId}` | Добавление вложенного ответа |
| `DELETE` | `/api/v1/comments/{commentId}` | Удаление комментария |

## Документация и тестирование API

Для работы с API доступны два инструмента:

- **Swagger UI** — интерактивная документация:
  [localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).
- **Postman** — готовая коллекция запросов:
  [media-portal.postman_collection.json](postman/media-portal.postman_collection.json).

Для использования коллекции импортируйте JSON-файл в Postman.
Коллекцию можно запускать целиком по порядку. **Create Video** сохраняет ID в `videoId` для чтения, обновления и удаления видео.
**Cleanup → Delete Article** удаляет статью после проверки комментариев.
Для проверки вложенных ответов выполните **Create Article → Create Comment → Add Reply (level 1) → Add Reply (level 2)**.
Коллекция подставит ID статьи, комментария и родительского ответа автоматически.
Для проверки конфликта выполните **Create Podcast with Episodes → Add Duplicate Episode (409)**.

## Демонстрационный сценарий проверки (curl)

Сценарий демонстрирует:

1. Создание, получение и обновление статьи.
2. Обработку ошибок и валидацию входных данных.
3. Создание подкаста с эпизодами.
4. Формирование многоуровневого дерева комментариев.
5. Хранение произвольных метаданных.
6. Каскадное удаление связанных комментариев.

### Подготовка

Запустите приложение:

```bash
docker compose up --build -d
```

Задайте базовый URL API:

```bash
BASE_URL="http://localhost:8080/api/v1"
```

Все последующие команды необходимо выполнять
в одной Bash-совместимой терминальной сессии.

### 1. Создание статьи

Ожидаемый HTTP-статус: `201 Created`.

```bash
curl -i -X POST "$BASE_URL/articles" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Архитектура Spring Boot 4",
    "content": "Разбор слоистой архитектуры и работы с базами данных.",
    "author": "Иван Иванов",
    "publishedAt": "2026-12-08T15:30:00"
  }'
```

Сохраните идентификатор созданной статьи из ответа сервера:

```bash
read -r -p "Article ID: " ARTICLE_ID
```

### 2. Получение и обновление статьи

Ожидаемый HTTP-статус: `200 OK`.

Получение статьи по идентификатору:

```bash
curl -i "$BASE_URL/articles/$ARTICLE_ID"
```

Обновление статьи:

```bash
curl -i -X PUT "$BASE_URL/articles/$ARTICLE_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Архитектура Spring Boot 4 (Обновлено)",
    "content": "Обновлённый текст статьи.",
    "author": "Иван Иванов",
    "publishedAt": "2026-12-08T16:00:00"
  }'
```

### 3. Проверка обработки ошибок

#### 3.1. Запрос несуществующей статьи

Ожидаемый HTTP-статус: `404 Not Found`,
если запись с указанным идентификатором отсутствует.

```bash
curl -i "$BASE_URL/articles/999"
```

#### 3.2. Отправка невалидных данных

Ожидаемый HTTP-статус: `400 Bad Request`
с деталями ошибок валидации по полям.

```bash
curl -i -X POST "$BASE_URL/articles" \
  -H "Content-Type: application/json" \
  -d '{"title": ""}'
```

### 4. Создание подкаста и эпизодов

#### 4.1. Создание подкаста с первым эпизодом

Ожидаемый HTTP-статус: `201 Created`.

```bash
curl -i -X POST "$BASE_URL/podcasts" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Java Backend Podcast",
    "episodes": [
      {
        "episodeNumber": 1,
        "title": "Пилотный выпуск",
        "audioUrl": "https://example.com/audio/ep1.mp3",
        "duration": 1800
      }
    ]
  }'
```

Сохраните идентификатор созданного подкаста:

```bash
read -r -p "Podcast ID: " PODCAST_ID
```

#### 4.2. Добавление второго эпизода

Ожидаемый HTTP-статус: `201 Created`.

```bash
curl -i -X POST "$BASE_URL/podcasts/$PODCAST_ID/episodes" \
  -H "Content-Type: application/json" \
  -d '{
    "episodeNumber": 2,
    "title": "Миграции БД с Flyway",
    "audioUrl": "https://example.com/audio/ep2.mp3",
    "duration": 2100
  }'
```

#### 4.3. Проверка структуры подкаста

```bash
curl -i "$BASE_URL/podcasts/$PODCAST_ID"
```

Ожидаемый результат: подкаст содержит два эпизода.

### 5. Работа с многоуровневым деревом комментариев

Комментарии хранятся в MongoDB и поддерживают
вложенные ответы и произвольные метаданные.

В результате выполнения следующих запросов
будет сформировано дерево:

```text
Статья
└── Читатель: Отличный разбор!
    └── Иван Иванов: Спасибо за отзыв!
        └── Читатель: Ждём продолжения про Docker!
```

#### 5.1. Создание корневого комментария

```bash
curl -i -X POST "$BASE_URL/comments" \
  -H "Content-Type: application/json" \
  -d "{
    \"contentType\": \"ARTICLE\",
    \"contentId\": $ARTICLE_ID,
    \"author\": \"Читатель\",
    \"text\": \"Отличный разбор!\",
    \"metadata\": {
      \"rating\": 5,
      \"platform\": \"web\"
    }
  }"
```

Сохраните идентификатор созданного комментария:

```bash
read -r -p "Comment ID: " COMMENT_ID
```

#### 5.2. Добавление ответа первого уровня

```bash
curl -i -X POST "$BASE_URL/comments/$COMMENT_ID/replies" \
  -H "Content-Type: application/json" \
  -d '{
    "author": "Иван Иванов",
    "text": "Спасибо за отзыв!"
  }'
```

Сохраните идентификатор созданного ответа
из поля `replies[0].id`:

```bash
read -r -p "Reply ID: " REPLY_ID
```

#### 5.3. Добавление вложенного ответа второго уровня

Для указания родительского ответа используется
query-параметр `parentReplyId`.

```bash
curl -i -X POST \
  "$BASE_URL/comments/$COMMENT_ID/replies?parentReplyId=$REPLY_ID" \
  -H "Content-Type: application/json" \
  -d '{
    "author": "Читатель",
    "text": "Ждём продолжения про Docker!"
  }'
```

#### 5.4. Получение полного дерева комментариев статьи

```bash
curl -i \
  "$BASE_URL/comments?contentType=ARTICLE&contentId=$ARTICLE_ID"
```

Ожидаемый результат:

- Корневой комментарий.
- Произвольные метаданные `rating` и `platform`.
- Ответ первого уровня.
- Вложенный ответ второго уровня.

### 6. Удаление контента и каскадная очистка комментариев

#### 6.1. Удаление статьи

Ожидаемый HTTP-статус: `204 No Content`.

```bash
curl -i -X DELETE "$BASE_URL/articles/$ARTICLE_ID"
```

При удалении статьи должны быть удалены:

- Запись статьи из PostgreSQL.
- Связанные комментарии из MongoDB.
- Все вложенные ответы этих комментариев.

#### 6.2. Проверка удаления статьи

Ожидаемый HTTP-статус: `404 Not Found`.

```bash
curl -i "$BASE_URL/articles/$ARTICLE_ID"
```

#### 6.3. Проверка удаления связанных комментариев

```bash
curl -i \
  "$BASE_URL/comments?contentType=ARTICLE&contentId=$ARTICLE_ID"
```

Ожидаемый результат: связанные со статьёй комментарии отсутствуют.

## Результаты демонстрационного сценария

| Проверяемый сценарий | Ожидаемый результат |
|---|---|
| Создание статьи | `201 Created` |
| Получение статьи | `200 OK` |
| Обновление статьи | `200 OK` |
| Запрос несуществующей статьи | `404 Not Found` |
| Отправка невалидных данных | `400 Bad Request` |
| Создание подкаста | `201 Created` |
| Добавление эпизода | `201 Created` |
| Создание комментария | Комментарий сохранён в MongoDB |
| Добавление вложенных ответов | Сформировано дерево комментариев |
| Хранение метаданных | Метаданные сохранены |
| Удаление статьи | `204 No Content` |
| Каскадное удаление | Связанные комментарии отсутствуют |
