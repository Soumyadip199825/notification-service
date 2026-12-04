# Notification Service

A Spring Boot REST service for creating and managing per-user notifications, backed by PostgreSQL. It supports paginated retrieval, filtering by read status, unread counts, bulk "mark all as read", and a per-user sequence number that stays correct under concurrent requests.

## Tech Stack

- Java 17+ and Spring Boot 3.x
- Spring Web, Spring Data JPA (Hibernate)
- PostgreSQL (run locally in a Docker container via Docker Compose)
- Docker and Docker Compose
- MapStruct (entity to response mapping)
- Lombok
- Bean Validation (Jakarta Validation)

## Features

- Create notifications for a user (`UNREAD` / `READ` status, typed events)
- Paginated retrieval of a user's notifications using Spring Data `Pageable`
- Optional filtering by notification status
- Unread notification count per user
- Mark a single notification as read, or mark all of a user's notifications as read in one bulk update
- **Per-user sequence numbers** that stay unique and ordered under concurrent writes (see below)
- Centralized error handling with `@RestControllerAdvice` and a custom exception (`NotificationNotFoundException`)
- Structured error and validation error responses
- DTO layer with MapStruct, so entities are never exposed directly
- Composite indexes on `(user_id, created_at)` and `(user_id, status)` for the main query patterns
- Dockerized PostgreSQL setup with Docker Compose, using a named volume so data persists across restarts

## Project Structure

```
com.soumyadip.notificationservice
├── controller   # REST endpoints
├── service      # Business logic (NotificationService)
├── repository   # Spring Data JPA repositories
├── entity       # Notification, UserSequence
├── dto          # Request / response objects
├── mapper       # MapStruct mappers
├── enums        # NotificationType, NotificationStatus
└── exception    # Custom exceptions and global handler
```

## API Endpoints

Base path: `/notifications`

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/notifications` | Create a notification |
| `GET` | `/notifications/users/{userId}` | List a user's notifications (paginated). Optional `status` filter |
| `GET` | `/notifications/users/{userId}/unread-count` | Get the unread notification count |
| `PATCH` | `/notifications/{notificationId}/read` | Mark one notification as read |
| `PATCH` | `/notifications/users/{userId}/read-all` | Mark all of a user's notifications as read |

### Examples

Create a notification:

```bash
curl -X POST http://localhost:8080/notifications \
  -H "Content-Type: application/json" \
  -d '{
        "userId": 1,
        "eventType": "<NotificationType value>",
        "title": "Welcome",
        "message": "Your account has been created"
      }'
```

List notifications (paginated):

```bash
curl "http://localhost:8080/notifications/users/1?page=0&size=10"
```

List only unread notifications:

```bash
curl "http://localhost:8080/notifications/users/1?status=UNREAD&page=0&size=10"
```

Unread count:

```bash
curl http://localhost:8080/notifications/users/1/unread-count
```

Mark one as read / mark all as read:

```bash
curl -X PATCH http://localhost:8080/notifications/10/read
curl -X PATCH http://localhost:8080/notifications/users/1/read-all
```

### Error Responses

Not found (`404`):

```json
{
  "timestamp": "2026-12-04T10:00:00",
  "status": 404,
  "error": "NOT_FOUND",
  "message": "Notification not found with id: 10"
}
```

Validation failure (`400`):

```json
{
  "timestamp": "2026-12-04T10:00:00",
  "status": 400,
  "errors": {
    "title": "must not be blank"
  }
}
```

## Design Notes

### Per-user sequence numbers under concurrency

Each notification carries a `sequenceNumber` that increases per user. Sequence state is stored in a separate `user_sequence` table, one row per user (`userId`, `nextSequence`).

To avoid two concurrent requests for the same user receiving the same number, the sequence row is read with a **pessimistic write lock** (`@Lock(LockModeType.PESSIMISTIC_WRITE)`, which becomes `SELECT ... FOR UPDATE` in PostgreSQL). Concurrent creates for the same user are serialized on that row, while requests for different users do not block each other.

### Indexing

The `notifications` table has composite indexes matching the two main access patterns:

- `idx_user_created (user_id, created_at)`: a user's notifications ordered by time
- `idx_user_status (user_id, status)`: filtering by status and counting unread

### Bulk update

`markAllAsRead` runs as a single `UPDATE ... WHERE user_id = ? AND status = 'UNREAD'` query instead of loading and saving each entity.

## Running Locally

### Prerequisites

- Java 17 or higher
- Maven
- Docker and Docker Compose (used to run PostgreSQL)

### Setup

1. Start PostgreSQL with Docker Compose:

   ```bash
   docker compose up -d
   ```

   This starts a `postgres:16` container named `notification-postgres` with a database called `notificationdb` on port `5432`. Data is stored in the `postgres_data` volume, so it survives container restarts. The credentials in `docker-compose.yml` are for local development only.

2. Configure `src/main/resources/application.yml` to match the container:

   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/notificationdb
       username: postgres
       password: postgres

     jpa:
       show-sql: true
       hibernate:
         ddl-auto: update
       properties:
         hibernate:
           format_sql: true
   ```

   `show-sql` and `format_sql` print the generated SQL to the console, which is useful during development.

3. Run the application:

   ```bash
   mvn spring-boot:run
   ```

The service starts on `http://localhost:8080`.

## Roadmap

Planned, not yet implemented:

- [ ] Dockerfile for the application itself (PostgreSQL already runs in Docker via Docker Compose)
- [ ] Kafka integration to publish and consume notification events
- [ ] Redis caching for unread counts
- [ ] Unit and integration tests
- [ ] Swagger / OpenAPI documentation

## Author

Soumyadip Poddar