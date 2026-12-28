# Life Manager

This is a Kotlin Multiplatform project targeting Android, iOS, Desktop (JVM), and Server.

* [/composeApp](./composeApp/src) contains the Compose Multiplatform applications.
* [/server](./server/src/main/kotlin) contains the Ktor server application.
* [/shared](./shared/src) contains code shared between targets.
* [/iosApp](./iosApp/iosApp) contains the iOS application entry point.

## What is already implemented

The server now has a working H2 database through Exposed, basic user registration and PIN login, JWT authentication, spaces, and task CRUD. Protected routes verify the JWT and use its `userId` claim to restrict access to owned spaces and tasks.

The API already supports:

- creating users and logging in with a PIN;
- issuing and validating JWT tokens;
- listing, creating, updating, and deleting spaces;
- listing, creating, updating, deleting, and completing tasks;
- filtering task titles with `q`;
- storing repetition configuration in JSON;
- creating missing database tables and columns at startup;
- serializing API responses as JSON.

The server currently uses an H2 database in `./data/life_manager`. Startup creates the schema but does not seed a default user or space; register a user, log in, then create a space before adding tasks. Recurring task completion is not fully implemented yet.

## Current task: server enhancement

The next task is to review and harden the server before expanding it with new domains. The immediate goal is to make the existing models, authentication flow, database ownership rules, and HTTP behavior consistent and verifiable.

### Authentication

-[ ] review JWT validation, issuer, audience, signing secret, and token lifetime;
-[ ] make missing or invalid `userId` claims fail safely instead of relying on `!!`;
-[ ] verify that valid tokens are accepted and that malformed, expired, or old tokens are rejected;
-[ ] replace the development fallback JWT secret for production use;
-[ ] add integration tests covering login, protected routes, and access with another user's data;
-[ ] test the PIN hashing and verification behavior, including invalid credentials and edge cases;
-[ ] verify and improve unauthorized, forbidden, and missing-resource responses.

### Server review

1. Review all server domain models for invalid states and inconsistent field types or validation rules.
2. Review request DTOs separately from database and shared domain models.
3. Review transaction boundaries and ensure that repository operations are atomic.
4. Check every repository operation for correct ownership checks and delete/update semantics.
5. Implement complete recurrence advancement for repeating tasks.
6. Replace ad-hoc startup schema updates with an explicit migration strategy.
7. Centralize exception-to-HTTP-response handling instead of exposing internal exceptions or incomplete `TODO` behavior.
8. Add `404`, `400`, `401`, and `403` tests and ensure they are used consistently.
9. Add a real, lightweight health/readiness endpoint for process and database checks.
10. Add integration tests with isolated databases and a test lifecycle that does not depend on local H2 files.

Additional ideas that are easy to miss:

-[ ] add concurrency and race-condition tests for task completion and repeated updates;
-[ ] add database constraints and foreign keys that match the repository assumptions;
-[ ] ensure the API cannot modify or delete another user's space or task;
-[ ] validate resource names, text lengths, numeric ranges, and malformed IDs centrally;
-[ ] add structured server logs and request IDs to diagnose authentication and database errors;
-[ ] consider cancellation, soft deletion, or archive state for tasks and spaces;
-[ ] document the API with OpenAPI and include example requests and responses;
-[ ] configure CORS explicitly for Android, desktop, and future browser clients;
-[ ] add environment-based configuration for port, database URL, JWT secret, and timeouts;
-[ ] add metrics and graceful shutdown for deployment;
-[ ] add shops, wallets, and currencies only after the task/space authorization model is stable.

## Authentication API

### Create a user

```text
POST /api/v1/users
```

```json
{
  "name": "Piotr",
  "pin": "1234"
}
```

A successful response contains the created user ID.
The name must be unique (names are matched without regard to letter case).

### Log in

```text
POST /api/v1/auth/login
```

```json
{
  "name": "Piotr",
  "pin": "1234"
}
```

A successful response contains:

```json
{
  "name": "Piotr",
  "token": "<jwt>"
}
```

Send the token in protected requests:

```text
Authorization: Bearer <jwt>
```

Set the signing secret before running the server:

```sh
export LIFE_MANAGER_JWT_SECRET="<a-long-random-secret>"
```

If `LIFE_MANAGER_JWT_SECRET` is absent, the server uses a development fallback secret. It must not be used outside local development.

## Server API

All routes except user creation and login require a valid JWT.

### Spaces

- `GET /api/v1/spaces` - list spaces owned by the logged-in user;
- `POST /api/v1/spaces` - create a space;
- `PUT /api/v1/spaces/{id}` - update an owned space;
- `DELETE /api/v1/spaces/{id}` - delete an owned space.

### Tasks

- `GET /api/v1/spaces/{spaceId}/tasks?q=term` - list tasks and optionally filter them by title;
- `POST /api/v1/spaces/{spaceId}/tasks` - create a task;
- `PUT /api/v1/spaces/{spaceId}/tasks/{id}` - update a task;
- `DELETE /api/v1/spaces/{spaceId}/tasks/{id}` - delete a task;
- `POST /api/v1/spaces/{spaceId}/tasks/{id}/complete` - complete a task.

The server verifies that spaces and tasks belong to the authenticated user. Completing a non-recurring task marks it as done. Repeating task completion is currently unfinished.

## Database

The H2 database is configured in `DatabaseConfig.kt`:

```text
jdbc:h2:./data/life_manager;MODE=MYSQL;IGNORECASE=TRUE
```

On startup, Exposed creates missing tables and columns; no default user or space is inserted. Existing database files are not automatically cleaned up. Test databases and local database files should not be committed to the repository.

## Build and run Android

```sh
./gradlew :composeApp:assembleDebug
```

## Build and run Desktop

```sh
./gradlew :composeApp:run
```

## Build and run Server

```sh
./gradlew :server:run
```

The server listens on `0.0.0.0` and uses the configured `SERVER_PORT`.

## Build and run iOS

Open the [/iosApp](./iosApp) directory in Xcode and run the application.

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
