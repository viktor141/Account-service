# Кэширование в Account Service

## Обзор

В проект добавлено кэширование данных с использованием Redis для повышения производительности приложения. Кэширование реализовано в сервисном слое для часто используемых операций.

## Реализованные возможности

### 1. Конфигурация Redis
- **Файл**: `src/main/java/com/rugid/account/config/RedisConfig.java`
- **Функции**:
  - Настройка RedisTemplate с JSON сериализацией
  - Конфигурация CacheManager с TTL 30 минут
### 2. Кэширование в сервисах

#### UserService
- `@Cacheable` для методов получения данных пользователя
- `@CacheEvict` для методов обновления профиля

#### CustomUserDetailsService
- `@Cacheable` для `loadUserByUsername()` и `loadUserById()`
- Кэширование данных аутентификации

#### AccountPersistenceAdapter
- `@Cacheable` для всех методов получения данных аккаунтов
- `@CacheEvict` для методов изменения и удаления
- Различные стратегии ключей кэширования

### 3. Docker конфигурация

#### docker-compose.yaml
- **Redis контейнер**: `redis:7.2-alpine`
- **PostgreSQL контейнер**: `postgres:16.0-alpine`
- **Account Service**: собранный из Dockerfile
- **Volumes**: персистентное хранение данных Redis

## Запуск приложения

### 1. Локальный запуск с Docker Compose

```bash
# Сборка и запуск всех сервисов
docker-compose up --build
```

### 2. Проверка работы сервисов

```bash
# Проверка статуса контейнеров
docker-compose ps

# Просмотр логов
docker-compose logs account-service
docker-compose logs redis
docker-compose logs postgres
```

### 3. Тестирование кэширования

```bash
# Запуск конкретного теста кэширования
./gradlew test --tests CacheIntegrationTest
```

## Конфигурация

### Настройки кэша
- **TTL по умолчанию**: 30 минут
- **Сериализация**: JSON
- **Кэши**: `users`, `accounts`

## Мониторинг

### Redis CLI
```bash
# Подключение к Redis
docker exec -it redis-cache redis-cli

# Просмотр всех ключей
KEYS *

# Просмотр информации о памяти
INFO memory

# Просмотр статистики
INFO stats
```

### Spring Boot Actuator
- Endpoint: `/actuator/caches` - информация о кэшах
- Endpoint: `/actuator/health` - состояние Redis

### Мониторинг производительности
```bash
# Просмотр логов с временными метками
docker-compose logs -f account-service | grep "Cache"

# Мониторинг Redis
docker exec -it redis-cache redis-cli monitor
```
