# ТЗ: HADI Workflow Backend для личных экспериментов

## 1. Назначение проекта

Разработать backend-приложение без фронтенда для полного ведения личных HADI-циклов:

**H — Hypothesis** → **A — Action** → **D — Data** → **I — Insight**

Сервис должен позволять:
- создавать и редактировать гипотезы;
- задавать план действий и правила проведения эксперимента;
- запускать цикл в работу;
- собирать наблюдения и метрики по ходу цикла;
- завершать сбор данных;
- проводить формальный анализ результата;
- получать итоговый verdict по правилам;
- хранить историю событий и обеспечивать строгий workflow со статусами и ограничениями.

Проект должен быть ориентирован на:
- личные эксперименты в области продуктивности и здоровья;
- качественную демонстрацию backend-навыков;
- высокий уровень unit/integration testing;
- строгий quality gate.

---

## 2. Цели проекта

### 2.1 Бизнес-цель
Сделать сервис, который помогает вести личные эксперименты не в заметках и таблицах, а в виде формализованного цикла с чёткими правилами, метриками и итоговым выводом.

### 2.2 Инженерная цель
Использовать проект как демонстрационный backend-проект для портфолио/собеседований, где хорошо видны:
- работа с доменной моделью;
- state machine / workflow;
- REST API;
- БД и миграции;
- unit/integration tests;
- mutation testing;
- quality gate.

---

## 3. Технологический стек

### 3.1 Обязательный стек
- **Java 21**
- **Spring Boot 3.x**
- **Spring Web**
- **Spring Validation**
- **Spring Data JPA**
- **PostgreSQL**
- **Flyway**
- **JUnit 5**

### 3.2 Рекомендуемый стек
- **Mockito**
- **AssertJ**
- **Testcontainers**
- **JaCoCo**
- **PIT Mutation Testing**
- **Spotless**
- **Checkstyle**
- **SpotBugs**
- **SonarQube**

---

## 4. Ограничения и принципы реализации

### 4.1 Архитектурные ограничения
- Приложение **без фронтенда**.
- Взаимодействие только через **REST API**.
- Данные хранятся в **PostgreSQL**.
- Проект должен быть реализован как **modular monolith**.
- Основной акцент — на **доменной логике и тестируемости**, а не на интеграциях.

### 4.2 Продуктовые ограничения
- Версия **v1** работает только с **личными экспериментами**.
- В первой версии не требуется:
  - авторизация/аутентификация;
  - multi-user поддержка;
  - UI;
  - уведомления;
  - внешние интеграции;
  - сложная статистическая значимость;
  - AI/ML.

### 4.3 Инженерные принципы
- Не делать “CRUD ради CRUD”.
- Основная ценность проекта должна быть в:
  - строгом workflow;
  - правилах переходов между статусами;
  - формальном анализе результата;
  - инвариантах;
  - качестве тестов.

---

## 5. Основной пользовательский сценарий

Пользователь должен иметь возможность пройти полный цикл:

1. Создать черновик цикла.
2. Заполнить гипотезу.
3. Заполнить action plan.
4. Перевести цикл в состояние запуска.
5. Добавлять наблюдения/данные.
6. Завершить сбор данных.
7. Запустить анализ.
8. Получить итоговый verdict.
9. Закрыть цикл.

Пример гипотезы:
> Если делать неприятную задачу до 11:00, то уровень прокрастинации в течение дня снизится.

Пример метрики:
- `procrastination_score`
- baseline = `7.0`
- threshold = `<= 5.0`
- minimumObservations = `10`

---

## 6. Scope v1

### 6.1 Включить в v1
1. Управление HADI-циклами.
2. Строгая state machine.
3. Гипотеза с baseline, threshold и правилами оценки.
4. План действий.
5. Наблюдения и значения метрик.
6. Формальный анализ результата.
7. Вердикт по правилам.
8. История событий цикла.
9. REST API + БД + миграции.
10. Полноценный quality gate.

### 6.2 Не включать в v1
1. Пользователей и роли.
2. Уведомления.
3. Telegram/email интеграции.
4. Импорт/экспорт файлов.
5. Сравнение нескольких экспериментов на продвинутом уровне.
6. Визуальные графики.
7. Статистические тесты уровня p-value.

---

## 7. Доменная модель

### 7.1 ExperimentCycle
Главная сущность цикла.

**Поля:**
- `id: UUID`
- `title: String`
- `description: String`
- `status: CycleStatus`
- `createdAt: Instant`
- `startedAt: Instant?`
- `dataCollectionCompletedAt: Instant?`
- `analyzedAt: Instant?`
- `closedAt: Instant?`
- `cancelledAt: Instant?`
- `version: Long` — для optimistic locking

### 7.2 Hypothesis
Описание гипотезы и правил оценки.

**Поля:**
- `id: UUID`
- `cycleId: UUID`
- `statement: String`
- `expectedOutcome: String`
- `metricName: String`
- `metricUnit: String?`
- `baselineValue: BigDecimal`
- `targetThreshold: BigDecimal`
- `comparisonOperator: ComparisonOperator`
- `minimumObservations: Integer`
- `createdAt: Instant`
- `updatedAt: Instant`

### 7.3 ActionPlan
Описание правил проведения эксперимента.

**Поля:**
- `id: UUID`
- `cycleId: UUID`
- `actionDescription: String`
- `frequencyDescription: String`
- `plannedDurationDays: Integer`
- `complianceThresholdPercent: BigDecimal`
- `criticalFailureRule: String?`
- `createdAt: Instant`
- `updatedAt: Instant`

### 7.4 Observation
Единичное наблюдение в рамках цикла.

**Поля:**
- `id: UUID`
- `cycleId: UUID`
- `observationDate: LocalDate`
- `actionPerformed: Boolean`
- `metricValue: BigDecimal`
- `note: String?`
- `createdAt: Instant`
- `updatedAt: Instant`

### 7.5 AnalysisResult
Результат формального анализа цикла.

**Поля:**
- `id: UUID`
- `cycleId: UUID`
- `observationsCount: Integer`
- `complianceRatePercent: BigDecimal`
- `baselineValue: BigDecimal`
- `actualAverageValue: BigDecimal`
- `deltaValue: BigDecimal`
- `verdict: Verdict`
- `reasoning: String`
- `createdAt: Instant`

### 7.6 CycleEvent
История значимых событий цикла.

**Поля:**
- `id: UUID`
- `cycleId: UUID`
- `eventType: CycleEventType`
- `payloadJson: JSONB / TEXT`
- `createdAt: Instant`

---

## 8. Справочники и enum-ы

### 8.1 CycleStatus
- `DRAFT`
- `HYPOTHESIS_DEFINED`
- `ACTION_PLANNED`
- `RUNNING`
- `DATA_COLLECTION_COMPLETED`
- `ANALYZED`
- `CLOSED`
- `CANCELLED`

### 8.2 ComparisonOperator
- `LESS_THAN_OR_EQUAL`
- `GREATER_THAN_OR_EQUAL`

### 8.3 Verdict
- `CONFIRMED`
- `REJECTED`
- `INCONCLUSIVE`
- `INVALIDATED`

### 8.4 CycleEventType
Минимальный набор:
- `CYCLE_CREATED`
- `HYPOTHESIS_SAVED`
- `ACTION_PLAN_SAVED`
- `CYCLE_STARTED`
- `OBSERVATION_ADDED`
- `OBSERVATION_UPDATED`
- `OBSERVATION_DELETED`
- `DATA_COLLECTION_COMPLETED`
- `ANALYSIS_COMPLETED`
- `CYCLE_CLOSED`
- `CYCLE_CANCELLED`

---

## 9. Workflow и state machine

### 9.1 Разрешённые переходы
- `DRAFT -> HYPOTHESIS_DEFINED`
- `HYPOTHESIS_DEFINED -> ACTION_PLANNED`
- `ACTION_PLANNED -> RUNNING`
- `RUNNING -> DATA_COLLECTION_COMPLETED`
- `DATA_COLLECTION_COMPLETED -> ANALYZED`
- `ANALYZED -> CLOSED`
- `DRAFT -> CANCELLED`
- `HYPOTHESIS_DEFINED -> CANCELLED`
- `ACTION_PLANNED -> CANCELLED`
- `RUNNING -> CANCELLED`
- `DATA_COLLECTION_COMPLETED -> CANCELLED`

### 9.2 Запрещённые сценарии
- Нельзя перейти в `RUNNING`, если не заполнены hypothesis и action plan.
- Нельзя перейти в `DATA_COLLECTION_COMPLETED`, если цикл не запущен.
- Нельзя анализировать цикл, если он не завершил сбор данных.
- Нельзя закрыть цикл без анализа.
- Нельзя добавлять/изменять observations после `ANALYZED`, `CLOSED`, `CANCELLED`.
- Нельзя менять hypothesis после перехода в `RUNNING`.
- Нельзя менять action plan после перехода в `RUNNING`.
- Нельзя повторно запускать `CLOSED` или `CANCELLED` цикл.

### 9.3 Поведение команд
Команды должны быть реализованы как явные use case / service methods, а не как произвольный PATCH статуса.

Пример:
- `startCycle(cycleId)`
- `completeDataCollection(cycleId)`
- `analyzeCycle(cycleId)`
- `closeCycle(cycleId)`
- `cancelCycle(cycleId)`

---

## 10. Бизнес-правила

### 10.1 Правила для Hypothesis
1. `statement` обязателен и не должен быть пустым.
2. `metricName` обязателен.
3. `baselineValue` обязателен.
4. `targetThreshold` обязателен.
5. `minimumObservations > 0`.
6. `comparisonOperator` обязателен.
7. В v1 допускается только одна основная метрика на цикл.

### 10.2 Правила для ActionPlan
1. `actionDescription` обязателен.
2. `frequencyDescription` обязателен.
3. `plannedDurationDays > 0`.
4. `complianceThresholdPercent` должен быть в диапазоне `0..100`.

### 10.3 Правила для Observation
1. Observation можно добавить только в статусе `RUNNING`.
2. `observationDate` должна входить в диапазон цикла:
   - не раньше даты старта;
   - не позже текущей даты;
3. `metricValue` обязателен.
4. Для одного цикла не должно быть двух observation на одну дату.
5. После анализа удаление и изменение observation запрещено.

### 10.4 Правила анализа
Анализ допустим только если:
1. статус цикла = `DATA_COLLECTION_COMPLETED`;
2. hypothesis заполнена;
3. action plan заполнен;
4. observations count >= `minimumObservations` — иначе verdict `INCONCLUSIVE`;
5. допускается анализ даже при низком compliance, но это должно влиять на verdict.

---

## 11. Правила вычисления результата

### 11.1 Подготовка данных
Для v1 считать:
- `actualAverageValue = average(metricValue)` по всем observation;
- `complianceRatePercent = percentage(actionPerformed = true)`;
- `deltaValue = actualAverageValue - baselineValue`.

### 11.2 Правила verdict
#### CONFIRMED
Если одновременно выполняются условия:
1. observations count >= `minimumObservations`;
2. compliance rate >= `complianceThresholdPercent`;
3. threshold достигнут согласно `comparisonOperator`.

#### REJECTED
Если:
1. observations count >= `minimumObservations`;
2. compliance rate >= `complianceThresholdPercent`;
3. threshold не достигнут.

#### INCONCLUSIVE
Если хотя бы одно из условий:
1. недостаточно наблюдений;
2. слишком низкий compliance;
3. цикл завершён, но данных недостаточно для обоснованного вывода.

#### INVALIDATED
Оставить задел в модели, но в v1 можно присваивать этот статус только если:
- зафиксировано критическое нарушение протокола;
- либо реализован явный механизм invalidation.

> Примечание: INVALIDATED можно реализовать как опциональную часть v1. Если не успеваем, допустимо отложить в v1.1, но enum и место в модели заложить сразу.

### 11.3 Формирование reasoning
В `AnalysisResult.reasoning` должно формироваться короткое объяснение verdict, например:
- сколько было наблюдений;
- какой compliance;
- какой baseline;
- какой actual average;
- достигнут threshold или нет.

Пример:
> Собрано 12 наблюдений. Compliance составил 83.33%, что выше порога 70.00%. Среднее значение метрики 4.80 при baseline 7.00. Целевой threshold <= 5.00 достигнут. Verdict: CONFIRMED.

---

## 12. REST API

Все endpoint-ы префиксовать через `/api/v1`.

### 12.1 Cycles
#### Создать цикл
`POST /api/v1/cycles`

Request:
```json
{
  "title": "Утренние тренировки",
  "description": "Проверить, снижают ли утренние тренировки долю пропусков"
}
```

Response: `201 Created`

#### Получить список циклов
`GET /api/v1/cycles`

Поддержать фильтры по статусу.

#### Получить цикл по id
`GET /api/v1/cycles/{cycleId}`

#### Обновить базовую информацию о цикле
`PATCH /api/v1/cycles/{cycleId}`

Только в статусах до `RUNNING`.

#### Отменить цикл
`POST /api/v1/cycles/{cycleId}/cancel`

#### Закрыть цикл
`POST /api/v1/cycles/{cycleId}/close`

Только из статуса `ANALYZED`.

### 12.2 Hypothesis
#### Сохранить hypothesis
`PUT /api/v1/cycles/{cycleId}/hypothesis`

Request:
```json
{
  "statement": "Если тренироваться утром, я буду пропускать меньше тренировок",
  "expectedOutcome": "Доля пропусков снизится",
  "metricName": "miss_rate",
  "metricUnit": "%",
  "baselineValue": 40.0,
  "targetThreshold": 20.0,
  "comparisonOperator": "LESS_THAN_OR_EQUAL",
  "minimumObservations": 8
}
```

#### Получить hypothesis
`GET /api/v1/cycles/{cycleId}/hypothesis`

### 12.3 Action Plan
#### Сохранить action plan
`PUT /api/v1/cycles/{cycleId}/action-plan`

Request:
```json
{
  "actionDescription": "Тренироваться до 10:00 утра",
  "frequencyDescription": "3 раза в неделю",
  "plannedDurationDays": 14,
  "complianceThresholdPercent": 70.0,
  "criticalFailureRule": "Если за первую неделю не было ни одной утренней тренировки, эксперимент считается сорванным"
}
```

#### Получить action plan
`GET /api/v1/cycles/{cycleId}/action-plan`

### 12.4 Workflow commands
#### Запустить цикл
`POST /api/v1/cycles/{cycleId}/start`

#### Завершить сбор данных
`POST /api/v1/cycles/{cycleId}/complete-data-collection`

#### Провести анализ
`POST /api/v1/cycles/{cycleId}/analyze`

### 12.5 Observations
#### Добавить observation
`POST /api/v1/cycles/{cycleId}/observations`

Request:
```json
{
  "observationDate": "2026-04-20",
  "actionPerformed": true,
  "metricValue": 0.0,
  "note": "Тренировка была утром, энергии больше"
}
```

#### Получить observations цикла
`GET /api/v1/cycles/{cycleId}/observations`

#### Изменить observation
`PATCH /api/v1/cycles/{cycleId}/observations/{observationId}`

Допустимо только в статусе `RUNNING`.

#### Удалить observation
`DELETE /api/v1/cycles/{cycleId}/observations/{observationId}`

Допустимо только в статусе `RUNNING`.

### 12.6 Analysis
#### Получить analysis result
`GET /api/v1/cycles/{cycleId}/analysis`

#### Получить summary цикла
`GET /api/v1/cycles/{cycleId}/summary`

Должен возвращать агрегированную карточку цикла:
- базовая информация;
- hypothesis;
- action plan;
- observation statistics;
- verdict;
- reasoning.

### 12.7 Events
#### Получить историю событий
`GET /api/v1/cycles/{cycleId}/events`

---

## 13. Ошибки API

### 13.1 Формат ошибок
Нужен единый формат ошибки, например:

```json
{
  "code": "INVALID_STATE_TRANSITION",
  "message": "Cycle cannot be started because hypothesis or action plan is missing",
  "details": {
    "cycleId": "...",
    "currentStatus": "HYPOTHESIS_DEFINED"
  },
  "timestamp": "2026-04-20T12:00:00Z"
}
```

### 13.2 Минимальный список кодов
- `VALIDATION_ERROR`
- `NOT_FOUND`
- `INVALID_STATE_TRANSITION`
- `BUSINESS_RULE_VIOLATION`
- `CONFLICT`
- `UNEXPECTED_ERROR`

### 13.3 HTTP коды
- `200 OK`
- `201 Created`
- `204 No Content`
- `400 Bad Request`
- `404 Not Found`
- `409 Conflict`
- `422 Unprocessable Entity` — опционально
- `500 Internal Server Error`

---

## 14. Требования к БД

### 14.1 Общие требования
- Схема БД управляется через **Flyway**.
- Все таблицы имеют primary key.
- Для критичных таблиц использовать индексы.
- Использовать внешние ключи.
- Для уникальности observation по дате: уникальный индекс `(cycle_id, observation_date)`.

### 14.2 Минимальный набор таблиц
- `experiment_cycle`
- `hypothesis`
- `action_plan`
- `observation`
- `analysis_result`
- `cycle_event`

### 14.3 Рекомендации по аудиту
- timestamps на создание/обновление;
- version column для optimistic locking у корневой сущности.

---

## 15. Архитектурная структура проекта

Рекомендуемая структура по модулям:

```text
com.example.hadi
├── common
│   ├── error
│   ├── validation
│   └── config
├── cycle
│   ├── api
│   ├── application
│   ├── domain
│   ├── persistence
│   └── mapper
├── hypothesis
│   ├── api
│   ├── application
│   ├── domain
│   ├── persistence
│   └── mapper
├── actionplan
│   ├── api
│   ├── application
│   ├── domain
│   ├── persistence
│   └── mapper
├── observation
│   ├── api
│   ├── application
│   ├── domain
│   ├── persistence
│   └── mapper
├── analysis
│   ├── api
│   ├── application
│   ├── domain
│   └── persistence
└── event
    ├── application
    ├── domain
    └── persistence
```

### 15.1 Обязательные слои
- **api/controller** — REST layer
- **application/service/use case** — orchestration
- **domain** — бизнес-правила, state machine, calculators
- **persistence** — JPA entities/repositories
- **mapper** — преобразование DTO ↔ domain/persistence

### 15.2 Ключевой принцип
Критическая бизнес-логика должна жить не в controller и не в repository, а в **domain/application services**, чтобы её можно было легко unit-тестировать.

---

## 16. Нефункциональные требования

### 16.1 Поддерживаемость
- Код должен быть читаемым и предсказуемым.
- Методы не должны быть перегружены ответственностью.
- Не допускать “God service”.

### 16.2 Наблюдаемость
Минимум:
- структурированные логи ключевых команд;
- логирование ошибок;
- логирование переходов между статусами.

### 16.3 Производительность
Для v1 специальных требований по высокой нагрузке нет.
Но API должно работать корректно и стабильно на обычной локальной разработческой нагрузке.

### 16.4 Конкурентность
- Учесть возможность конфликтующих запросов при изменении одного цикла.
- Использовать optimistic locking там, где это уместно.

---

## 17. Требования к тестированию

Тестирование — приоритет №1.

### 17.1 Unit tests — обязательно
Покрыть unit-тестами:
1. state machine / workflow rules;
2. validators;
3. analysis engine;
4. compliance calculator;
5. verdict engine;
6. переходы статусов;
7. edge cases и boundary values.

### 17.2 Integration tests — обязательно
Покрыть integration-тестами:
1. REST endpoints;
2. persistence + PostgreSQL через Testcontainers;
3. миграции Flyway;
4. уникальные ограничения БД;
5. сценарии команд end-to-end на уровне API/сервисов.

### 17.3 Что протестировать обязательно
#### Workflow
- успешные переходы;
- запрещённые переходы;
- повторный start/close/cancel;
- попытка изменения данных после `RUNNING` / `ANALYZED`.

#### Hypothesis
- обязательность полей;
- минимум наблюдений;
- невалидные значения baseline/threshold.

#### Action plan
- невалидный compliance threshold;
- невалидная длительность;
- пустое описание действия.

#### Observation
- нельзя добавить observation до старта;
- нельзя добавить после анализа;
- нельзя добавить на дату вне диапазона;
- нельзя добавить дубликат по дате.

#### Analysis
- confirmed case;
- rejected case;
- inconclusive due to insufficient observations;
- inconclusive due to low compliance;
- граничные значения threshold;
- граничные значения compliance.

### 17.4 Mutation testing
Использовать PIT минимум для доменного слоя:
- workflow/state machine;
- verdict engine;
- calculators/validators.

---

## 18. Quality Gate

### 18.1 Минимальные требования
- все unit tests проходят;
- все integration tests проходят;
- migration tests проходят;
- formatting/lint checks проходят;
- нет blocker/critical issues в статическом анализе.

### 18.2 Целевые метрики покрытия
- **Line coverage: не ниже 85%**
- **Branch coverage: не ниже 75%**
- **Domain/Application layer coverage: не ниже 90%**

### 18.3 Mutation testing
- **Mutation score для core domain: не ниже 65%**
- целевой ориентир: **70%+**

### 18.4 Статический анализ
- 0 blocker issues
- 0 critical issues
- 0 major security issues
- минимизировать code smells в core domain

### 18.5 CI pipeline
Pipeline должен включать шаги:
1. compile
2. unit tests
3. integration tests
4. jacoco report
5. PIT mutation tests
6. spotless/checkstyle/spotbugs
7. sonar (если подключён)

---

## 19. README и документация

Разработчик должен подготовить README, в котором есть:

1. **Описание проблемы** — зачем нужен HADI backend.
2. **Описание домена** — что такое H/A/D/I в рамках проекта.
3. **Основные use cases**.
4. **Описание state machine**.
5. **Описание verdict logic**.
6. **Инструкция по запуску локально**.
7. **Инструкция по запуску тестов**.
8. **Описание quality gate**.
9. **Примеры API-запросов**.

Желательно добавить:
- диаграмму статусов;
- схему сущностей;
- примеры реальных личных экспериментов.

---

## 20. Критерии приёмки

Проект считается принятым, если выполнены все условия ниже.

### 20.1 Функциональные критерии
1. Можно создать цикл.
2. Можно сохранить hypothesis.
3. Можно сохранить action plan.
4. Можно запустить цикл только при выполнении предусловий.
5. Можно добавлять observations только во время выполнения цикла.
6. Можно завершить сбор данных.
7. Можно выполнить анализ.
8. Можно получить verdict и reasoning.
9. Можно закрыть цикл после анализа.
10. История событий сохраняется и доступна через API.

### 20.2 Качественные критерии
1. Есть unit tests на core domain.
2. Есть integration tests с PostgreSQL/Testcontainers.
3. Есть Flyway миграции.
4. Есть единый формат ошибок API.
5. Есть quality gate по покрытию и статическому анализу.
6. В core domain нет критичной бизнес-логики, спрятанной в controller/repository.

### 20.3 Демонстрационные критерии
1. Проект можно запустить локально.
2. Проект можно показать через Postman/curl.
3. README даёт понятную картину домена, архитектуры и качества.
4. Тестовый контур демонстрирует зрелость инженерного подхода.

---

## 21. Рекомендуемый порядок реализации

### Этап 1. Каркас проекта
- Spring Boot проект
- базовая структура модулей
- подключение PostgreSQL
- Flyway
- базовый health запуск

### Этап 2. Домен и БД
- сущности
- enum-ы
- миграции
- репозитории

### Этап 3. Workflow
- state machine
- команды start / complete-data-collection / analyze / close / cancel
- проверки переходов

### Этап 4. Hypothesis / Action Plan / Observation
- CRUD-команды в допустимых состояниях
- валидации
- ограничения БД

### Этап 5. Analysis engine
- calculators
- verdict logic
- reasoning builder

### Этап 6. API и ошибки
- REST controllers
- DTO
- exception handling
- error model

### Этап 7. Тесты
- unit tests
- integration tests
- migration tests
- mutation tests

### Этап 8. Полировка
- README
- quality gate
- CI pipeline
- refactoring

---

## 22. Что особенно важно для разработчика

1. **Главная ценность проекта — не список endpoint-ов, а доменная логика.**
2. **State machine и verdict engine — ядро проекта.**
3. **Тесты должны проверять правила, а не только happy path.**
4. **Не раздувать v1 ненужными интеграциями и сложной статистикой.**
5. **Каждое бизнес-ограничение должно быть выражено либо в доменной модели, либо явно в use case/service, и покрыто тестом.**

---

## 23. Возможные расширения после v1

В roadmap, но не в текущий scope:
- шаблоны экспериментов;
- повторный запуск цикла по шаблону;
- сравнение нескольких завершённых циклов;
- напоминания о внесении observations;
- экспорт summary в markdown/pdf;
- интеграция с Telegram;
- продвинутые статистические методы.

---

## 24. Итог

Итоговый результат разработки — это **качественный backend-сервис для ведения личных HADI-циклов**, который:
- имеет строгий workflow;
- формально анализирует результат;
- хранит данные и историю;
- предоставляет REST API;
- покрыт сильными unit/integration tests;
- проходит строгий quality gate;
- выглядит как зрелый инженерный pet-проект для портфолио.
