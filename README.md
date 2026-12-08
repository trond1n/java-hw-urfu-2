# Media Portal — Backend Content Management System

REST API сервис для управления контентом медиа-портала
(статьи, видео, подкасты и эпизоды) с системой вложенных комментариев.

## Стек технологий

- **Java 21**, **Spring Boot 4** (Web MVC, Data JPA, Data MongoDB, Validation)
- **PostgreSQL 17**, **Flyway** (миграции реляционной схемы БД)
- **MongoDB 7** (хранение комментариев с вложенными ответами)
- **JUnit 5**, **Mockito**, **MockMvc**, **Testcontainers**
- **Docker**, **Docker Compose**
- **Swagger / OpenAPI 3** (`springdoc-openapi`)

## Запуск проекта через Docker Compose

### 1. Клонирование репозитория

```bash
git clone <URL_вашего_репозитория>
cd media-portal
```

### 2. Запуск приложения

Запустите базы данных (PostgreSQL, MongoDB) и приложение:

```bash
docker compose up --build -d
```

После запуска будут доступны:

- **Приложение:** [http://localhost:8080](http://localhost:8080)
- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### 3. Остановка приложения

```bash
docker compose down
```

## Локальный запуск (без Docker для приложения)

### 1. Подготовка баз данных

Поднимите локально:

- PostgreSQL — порт `5432`, база данных `media_portal`.
- MongoDB — порт `27017`.

### 2. Настройка окружения

При необходимости переопределите переменные окружения:

| Переменная | Назначение |
|---|---|
| `SPRING_DATASOURCE_URL` | URL подключения к PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | Имя пользователя PostgreSQL |
| `SPRING_DATASOURCE_PASSWORD` | Пароль пользователя PostgreSQL |
| `SPRING_MONGODB_URI` | URI подключения к MongoDB |

Значения по умолчанию заданы в файле:

`src/main/resources/application.properties`

### 3. Запуск приложения

```bash
./gradlew bootRun
```

## Запуск тестов

Для выполнения модульных и интеграционных тестов:

```bash
./gradlew test
```

> Для выполнения интеграционных тестов необходимо запустить Docker,
> поскольку проект использует Testcontainers.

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

### Подкасты

| Метод | Эндпоинт | Описание |
|---|---|---|
| `GET` | `/api/v1/podcasts` | Получение списка подкастов |
| `POST` | `/api/v1/podcasts` | Создание подкаста |
| `GET` | `/api/v1/podcasts/{id}` | Получение подкаста |
| `PUT` | `/api/v1/podcasts/{id}` | Обновление подкаста |
| `DELETE` | `/api/v1/podcasts/{id}` | Удаление подкаста |

### Эпизоды подкастов

| Метод | Эндпоинт | Описание |
|---|---|---|
| `POST` | `/api/v1/podcasts/{id}/episodes` | Добавление эпизода |

### Комментарии и ответы (MongoDB)

| Метод | Эндпоинт | Описание |
|---|---|---|
| `GET` | `/api/v1/comments` | Получение комментариев |
| `POST` | `/api/v1/comments` | Создание комментария |
| `POST` | `/api/v1/comments/{commentId}/replies` | Добавление ответа |
| `DELETE` | `/api/v1/comments/{commentId}` | Удаление комментария |

## Тестирование API через Postman

Готовая коллекция запросов для тестирования API находится в файле:

[media-portal.postman_collection.json](postman/media-portal.postman_collection.json)

Импортируйте коллекцию в Postman для работы с API.