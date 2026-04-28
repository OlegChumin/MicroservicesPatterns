# Microservices Patterns Playground

## Текущий статус

Сейчас в репозитории подготовлен базовый шаблон Spring Boot приложения, от которого можно последовательно перейти к учебному мультипроекту по паттернам микросервисной архитектуры.

Принципы проекта:

- документация, README и пояснения в коде: на русском языке;
- application logs, технические сообщения и названия метрик: на английском языке;
- каждый паттерн должен быть воспроизводим локально;
- каждый сценарий должен иметь пошаговый запуск и ожидаемый результат;
- для интеграционных сценариев используется Docker Compose/Testcontainers;
- все примеры должны быть изолированы по модулям, чтобы их можно было запускать независимо.

## Что уже сделано

- создан стартовый Spring Boot шаблон;
- подключен `JaCoCo 0.8.14`;
- настроены отчёты покрытия `XML` и `HTML`;
- добавлена проверка минимального покрытия на этапе `check`;
- добавлен простой REST endpoint `GET /api/v1/platform/status`;
- включены базовые actuator endpoints для локальной диагностики.

## Как запускать текущий шаблон

### Запуск приложения

```bash
./gradlew bootRun
```

Для Windows:

```powershell
.\gradlew.bat bootRun
```

### Проверка endpoint

```bash
curl http://localhost:8080/api/v1/platform/status
```

### Запуск тестов и покрытия

```bash
./gradlew test jacocoTestReport
```

HTML-отчёт покрытия будет создан в каталоге:

```text
build/reports/jacoco/test/html/index.html
```

## Цель следующего этапа

Собрать учебный мультипроект, который показывает не только код паттернов, но и их поведение при запуске:

- запускаем сценарий;
- отправляем запросы;
- смотрим логи;
- анализируем метрики;
- проверяем отказоустойчивость;
- сравниваем поведение до и после применения паттерна.

## Целевая структура мультипроекта

На следующем шаге репозиторий стоит перевести в Gradle multi-project.

Пример целевой структуры:

```text
MicroservicesPatterns/
  build.gradle
  settings.gradle
  README.md
  docs/
  infrastructure/
  platform/
  shared/
  demos/
    demo-cqrs/
    demo-database-per-service/
    demo-circuit-breaker/
    demo-api-gateway/
    demo-service-discovery/
    demo-config-server/
    demo-saga-orchestration/
    demo-saga-choreography/
    demo-outbox/
    demo-idempotency/
    demo-retry-timeout-bulkhead/
    demo-observability/
    demo-event-driven/
```

## Детальный план создания мультипроекта

### Этап 1. Подготовка каркаса репозитория

1. Перевести текущий root-проект в aggregator/root build.
2. Добавить общие Gradle convention blocks:
   - Java toolchain;
   - dependency management;
   - единые версии библиотек;
   - JaCoCo;
   - test conventions;
   - formatting/checkstyle/spotbugs при необходимости.
3. Вынести общие настройки в `subprojects` или в отдельный build-logic модуль.
4. Зафиксировать правила именования модулей, пакетов, REST API и конфигураций.
5. Создать корневую структуру каталогов `docs`, `shared`, `platform`, `infrastructure`, `demos`.

Результат этапа: репозиторий уже multi-project, но ещё без полноценной бизнес-демонстрации.

### Этап 2. Базовая платформенная инфраструктура

1. Создать модуль `platform:observability-common`:
   - общие настройки логирования;
   - correlation id;
   - базовые метрики;
   - HTTP logging filters.
2. Создать модуль `shared:test-support`:
   - test fixtures;
   - base integration test config;
   - helper-классы для Testcontainers.
3. Создать модуль `shared:contracts`:
   - DTO для учебных сценариев;
   - event contracts;
   - common enums/errors.
4. Добавить `docker-compose` для инфраструктурных зависимостей.

Результат этапа: единая техническая база для всех демонстраций.

### Этап 3. Первый демонстрационный вертикальный срез

Сначала сделать один маленький, но полностью рабочий сценарий, чтобы проверить структуру проекта end-to-end.

Предлагаемый первый срез:

1. `demo-circuit-breaker:catalog-client`
2. `demo-circuit-breaker:catalog-provider`
3. вызов внешнего сервиса через HTTP;
4. fallback;
5. retry;
6. наблюдение через actuator и логи.

Результат этапа: понятный шаблон того, как будет оформляться каждый следующий паттерн.

### Этап 4. Паттерн CQRS

Цель: показать разделение command и query моделей.

План:

1. Создать `demo-cqrs:order-command-service`.
2. Создать `demo-cqrs:order-query-service`.
3. Добавить отдельные модели записи и чтения.
4. Настроить асинхронную репликацию read model.
5. Подготовить сценарии:
   - создание заказа;
   - задержка обновления read model;
   - чтение консистентного и неконсистентного состояния.
6. Добавить диаграммы последовательности и объяснение trade-offs.

Что нужно показать пользователю:

- зачем CQRS нужен;
- где растёт сложность;
- как проявляется eventual consistency;
- какие логи и метрики смотреть.

### Этап 5. Паттерны работы с базами данных

Здесь нужен отдельный блок, потому что тема широкая.

Подпаттерны:

1. Database per Service.
2. Shared database anti-pattern.
3. Transactional Outbox.
4. Read replicas / materialized views.
5. Idempotent consumer для повторной доставки событий.

План реализации:

1. `demo-database-per-service:customer-service`
2. `demo-database-per-service:order-service`
3. отдельные БД для каждого сервиса;
4. сценарий интеграции без прямого чтения чужой схемы;
5. отдельный негативный пример shared DB как anti-pattern;
6. сценарий outbox-публикации доменного события;
7. сценарий повторной доставки события и idempotent processing.

### Этап 6. Circuit Breaker и связанный resilience-набор

Нужно показывать не только сам circuit breaker, но и соседние паттерны, потому что по отдельности они плохо читаются.

Подпаттерны:

1. Circuit Breaker.
2. Retry.
3. Timeout.
4. Bulkhead.
5. Rate limiting.
6. Fallback.

План реализации:

1. `demo-circuit-breaker:billing-service`
2. `demo-circuit-breaker:payment-service`
3. инъекция контролируемых отказов;
4. профили для медленного ответа, ошибок 5xx и network timeout;
5. метрики состояния circuit breaker;
6. сценарии для half-open/open/closed состояний;
7. сравнительные тесты "без защиты" и "с защитой".

### Этап 7. API Gateway

1. Создать `demo-api-gateway:gateway-service`.
2. Подключить маршрутизацию к нескольким backend-сервисам.
3. Показать:
   - routing;
   - authentication propagation;
   - request aggregation;
   - centralized rate limiting;
   - edge logging.
4. Подготовить сценарии, где gateway упрощает клиентский API.

### Этап 8. Service Discovery и централизованная конфигурация

Подпаттерны:

1. Service Discovery.
2. Centralized Configuration.
3. Externalized configuration profiles.

План:

1. `demo-service-discovery:discovery-server`
2. `demo-service-discovery:service-a`
3. `demo-service-discovery:service-b`
4. `demo-config-server:config-server`
5. сценарий старта сервисов без жёстко заданных URL;
6. сценарий изменения конфигурации и перезагрузки настроек.

### Этап 9. Saga

Нужно показать оба подхода.

Подпаттерны:

1. Saga Orchestration.
2. Saga Choreography.

План:

1. `demo-saga-orchestration:order-orchestrator`
2. `demo-saga-orchestration:inventory-service`
3. `demo-saga-orchestration:payment-service`
4. `demo-saga-orchestration:shipping-service`
5. отдельный набор сервисов для choreography-варианта;
6. успешный сценарий;
7. сценарий с компенсацией;
8. сравнение сложности orchestration vs choreography.

### Этап 10. Event-Driven Communication

1. Добавить Kafka/RabbitMQ для отдельных демонстраций.
2. Создать `demo-event-driven:producer-service`.
3. Создать `demo-event-driven:consumer-service`.
4. Показать:
   - publish/subscribe;
   - dead letter handling;
   - replay;
   - ordering constraints;
   - duplicate delivery.

### Этап 11. Observability

Это должен быть обязательный слой, а не бонус.

Подпаттерны:

1. Centralized logging.
2. Metrics.
3. Distributed tracing.
4. Correlation ID propagation.
5. Health/readiness/liveness probes.

План:

1. подключить Micrometer;
2. подготовить Prometheus/Grafana;
3. добавить tracing;
4. описать, какие графики смотреть для каждого паттерна;
5. подготовить отдельные учебные dashboards.

### Этап 12. Документация и учебные сценарии

Для каждого демо-модуля нужно оформить одинаковый пакет документации:

1. цель паттерна;
2. проблема, которую он решает;
3. архитектурная схема;
4. состав сервисов;
5. как запустить;
6. какие запросы выполнить;
7. какие логи и метрики смотреть;
8. ожидаемое поведение;
9. ограничения и trade-offs;
10. когда паттерн не нужен.

## Список паттернов, которые стоит включить

Минимальный рекомендуемый набор:

1. CQRS
2. Database per Service
3. Shared Database anti-pattern
4. Circuit Breaker
5. Retry
6. Timeout
7. Bulkhead
8. Fallback
9. API Gateway
10. Service Discovery
11. Centralized Configuration
12. Saga Orchestration
13. Saga Choreography
14. Transactional Outbox
15. Event-Driven Communication
16. Idempotent Consumer
17. Distributed Tracing
18. Health Check / Readiness / Liveness
19. Centralized Logging
20. Metrics and Alerting

## Порядок реализации, которого я предлагаю придерживаться

Чтобы проект не расползся по сложности, делать в таком порядке:

1. root multi-project + shared modules;
2. observability baseline;
3. circuit breaker demo как первый vertical slice;
4. database per service;
5. CQRS;
6. outbox + idempotency;
7. API gateway;
8. service discovery + config server;
9. saga;
10. event-driven demos;
11. polishing документации, диаграмм и локальных сценариев запуска.

## Критерии готовности проекта

Проект можно считать качественно собранным, когда:

- каждый паттерн запускается локально;
- у каждого паттерна есть отдельный сценарий проверки;
- в README модуля есть объяснение на русском;
- логи всех сервисов читаемы и единообразны на английском;
- есть автотесты;
- есть интеграционные сценарии;
- есть покрытие JaCoCo;
- есть docker-compose для локального стенда;
- есть наблюдаемость через метрики, health и tracing.

## Ближайший следующий шаг

Следующим практическим шагом логично сделать именно переход к Gradle multi-project и создать первые модули:

1. `shared:contracts`
2. `shared:test-support`
3. `platform:observability-common`
4. `demo-circuit-breaker:provider`
5. `demo-circuit-breaker:client`

Это даст правильный фундамент, а не набор несвязанных single-service примеров.
