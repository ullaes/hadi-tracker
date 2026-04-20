# HADI Tracker

HADI Tracker - backend-сервис для ведения HADI-циклов (Hypothesis, Action, Data, Insight).

Что умеет:
- создавать и вести экспериментальные циклы;
- хранить гипотезу, план действий и наблюдения;
- считать результат анализа и verdict по циклу.

Базовый URL API: `http://localhost:8080/api/v1`

## Режимы БД

Приложение поддерживает 2 режима хранилища:
- `postgres` - рабочий режим с PostgreSQL (по умолчанию);
- `in-memory` - хранение в памяти процесса (удобно для локальной отладки без БД).

Переключение делается через Spring-конфигурацию:
- через переменную окружения: `HADI_STORAGE_TYPE=postgres|in-memory`;
- или через профиль: `--spring.profiles.active=in-memory`.

## Что нужно

Для запуска через Gradle:
- Java 21;
- Docker (только для режима `postgres`).

Для запуска через Docker:
- Docker;
- Docker Compose.

## Запуск через Gradle (режим postgres)

1. Поднимите PostgreSQL:

```bash
docker run --name hadi-postgres -p 5432:5432 \
  -e POSTGRES_DB=hadi_tracker \
  -e POSTGRES_USER=hadi \
  -e POSTGRES_PASSWORD=hadi \
  -d postgres:16-alpine
```

2. Запустите приложение:

Linux/macOS:

```bash
./gradlew bootRun
```

Windows:

```powershell
.\\gradlew.bat bootRun
```

По умолчанию используются параметры:
- `HADI_STORAGE_TYPE=postgres`;
- `JDBC_DATABASE_URL=jdbc:postgresql://localhost:5432/hadi_tracker`;
- `JDBC_DATABASE_USERNAME=hadi`;
- `JDBC_DATABASE_PASSWORD=hadi`.

## Запуск через Gradle (режим in-memory)

В этом режиме PostgreSQL не нужен.

Linux/macOS:

```bash
./gradlew bootRun --args='--spring.profiles.active=in-memory'
```

Windows:

```powershell
.\\gradlew.bat bootRun --args="--spring.profiles.active=in-memory"
```

Альтернатива через переменную окружения:
- `HADI_STORAGE_TYPE=in-memory`.

## Запуск через Docker Compose (режим postgres)

```bash
docker compose up --build
```

Команда поднимет:
- `db` (PostgreSQL);
- `app` (Spring Boot сервис).

Остановка:

```bash
docker compose down
```

Остановка с удалением volume БД:

```bash
docker compose down -v
```

## Запуск через Docker (режим in-memory)

Если нужен запуск без PostgreSQL:

```bash
docker compose run --rm -e HADI_STORAGE_TYPE=in-memory -p 8080:8080 app
```

## Проверка, что сервис запущен

Health-check:

```bash
curl http://localhost:8080/actuator/health
```

Ожидаемый ответ содержит `"status":"UP"`.

## Swagger UI

После запуска приложения откройте:
- `http://localhost:8080/swagger-ui/index.html` - Swagger UI;
- `http://localhost:8080/v3/api-docs` - OpenAPI JSON.

## Сборка и тесты

Linux/macOS:

```bash
./gradlew build
```

Windows:

```powershell
.\\gradlew.bat build
```
