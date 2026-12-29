# Life Manager

Life Manager is a personal task-management project built with Kotlin Multiplatform. It is intended for personal use and as a place to learn and experiment; it is not currently a production-ready service.

## Project scope

- **Android app:** Compose Multiplatform client.
- **Desktop app:** Compose for Desktop client targeting the JVM (including Linux).
- **Server:** Ktor/JVM API with an H2 database accessed through Exposed.
- **Shared code:** common models and API data classes used by the app and server.

The configured app targets are Android and Desktop/JVM. iOS and web are not currently configured targets.

### Planned clients and integrations

- Android home-screen widget for at-a-glance tasks and quick actions.
- A Linux desktop widget or equivalent Wayland integration. The target desktop environments and their integration mechanisms still need to be chosen.
- Push notifications to tell clients when server-side task changes may require a refresh.

These are plans, not currently implemented features.

## What works today

- Registering an account and logging in with a PIN.
- JWT-protected API access.
- Creating, listing, updating, and deleting spaces.
- Creating, listing, updating, deleting, and completing non-repeating tasks.
- Filtering tasks by title with the `q` query parameter.
- Storing data in a local H2 database.
- Android and Desktop/JVM app targets.

Task scheduling, task failure/expiry, repeating-task completion, sharing spaces, and notifications are not implemented yet.

## Server API

The API base path is `/api/v1`. Registration and login are public; all space and task routes require a JWT:

```text
Authorization: Bearer <jwt>
```

### Authentication

| Method and path | Request | Current response |
|---|---|---|
| `POST /api/v1/auth/register` | `{"name":"Piotr","pin":"1234"}` | `202 Accepted`, `{"name":"Piotr","token":"<jwt>"}` |
| `POST /api/v1/auth/login` | `{"name":"Piotr","pin":"1234"}` | `202 Accepted`, `{"name":"Piotr","token":"<jwt>"}` |

Registration names are unique without regard to letter case. Invalid login credentials return `401`; registration conflicts currently return `409`.

Set a signing secret before running the server:

```sh
export LIFE_MANAGER_JWT_SECRET="<a-long-random-secret>"
```

Without this environment variable the server uses a development fallback secret. Do not use that fallback outside local development.

### Spaces

| Method and path | Purpose |
|---|---|
| `GET /api/v1/spaces` | List spaces owned by the authenticated user; response is `{"spaces":[...]}`. |
| `POST /api/v1/spaces` | Create a space from `{"name":"Home"}`; responds with `201 Created` and `{"space":{...}}`. |
| `PUT /api/v1/spaces/{id}` | Rename an owned space using `{"name":"New name"}`; responds with `{"space":{...}}`. |
| `DELETE /api/v1/spaces/{id}` | Delete an owned space; responds with `204 No Content`. |

### Tasks

| Method and path | Purpose |
|---|---|
| `GET /api/v1/spaces/{spaceId}/tasks?q=term` | List tasks in an owned space; `q` optionally filters titles. Response is `{"tasks":[...]}`. |
| `POST /api/v1/spaces/{spaceId}/tasks` | Create a task; responds with `201 Created` and `{"task":{...}}`. |
| `PUT /api/v1/spaces/{spaceId}/tasks/{id}` | Update a task; responds with `{"task":{...}}`. |
| `DELETE /api/v1/spaces/{spaceId}/tasks/{id}` | Delete a task; responds with `204 No Content`. |
| `POST /api/v1/spaces/{spaceId}/tasks/{id}/complete` | Complete a task; responds with `{"task":{...}}`. |

Task create/update requests use this shape:

```json
{
  "title": "Example task",
  "description": "",
  "startEpochMillis": 1798498800000,
  "lifetimeMillis": 86400000,
  "repetition": null
}
```

The response task currently contains `id`, `title`, `description`, `startEpochMillis`, `lifetimeMillis`, `isDone`, and `repetition`. Repetition configuration is stored as JSON.

The server checks ownership for spaces and their tasks. Invalid path IDs and current validation failures return `400`; missing spaces/tasks also currently use `400` rather than `404`. The `StatusPages` plugin maps `ApiException` to `{"message":"..."}`, but other malformed requests and unexpected errors do not yet have a consistent API error contract. `GET /` currently returns the static text `Life Manager API`; it is not a database readiness check.

## Current task model and actual gaps

- A task has a start timestamp, a lifetime, a completion flag, and optional repetition data. `Task.isActive(now)` calculates whether a task is currently within its time window; it does not persist expiry or failure.
- The app currently creates tasks with a start time of now and a fixed 24-hour lifetime. There is no user-configurable deadline yet.
- Completing a non-repeating task sets `isDone`. Completing a repeating task reaches an unimplemented `TODO` in the server and fails.
- The weekly, monthly, and custom repetition types have unimplemented scheduling methods. The database has a `repetitionIndex` column, but recurrence advancement does not use it.
- No server-side worker checks task schedules, marks overdue tasks, or advances repeating tasks.

The main work is therefore defining and implementing the task lifecycle, not adding more placeholder repetition types. Decide what a task's scheduled start, due time, completion, expiry/failure, and recurring occurrence mean before building the worker around them.

## Implementation roadmap

Work through this list in order. Keep the scope appropriate for a personal app; deployment infrastructure and extra product domains can wait unless they become useful.

- [ ] **Define task lifecycle rules.** Decide whether a task has a due date or a start plus duration; define statuses for pending, completed, and missed/expired tasks; specify what happens when a repeating occurrence is completed or missed. Decide how repetition windows, time zones, daylight-saving changes, and missed intervals behave.
- [ ] **Implement task scheduling and repetition.** Replace the unfinished repetition methods with testable domain logic. Persist the schedule and current occurrence consistently, and expose the relevant state through the shared models and API.
- [ ] **Add a server-side task processor.** Run it as a managed background coroutine/job, not on Ktor's request/event-loop thread. It should find due tasks, mark incomplete expired occurrences as missed, and advance or create repeating occurrences according to the agreed rules. Make processing transactional and safe to retry so restarts or overlapping runs do not process an occurrence twice.
- [ ] **Cover task lifecycle behavior with tests.** Add focused domain tests for schedule boundaries and recurrence, plus server/repository tests for completion, expiry, retries, and ownership. Use an isolated test database rather than depending on the local H2 file.
- [ ] **Tighten the server API where the task model requires it.** Use consistent `400`, `401`, `403`, and `404` responses; centralize expected request/validation errors through `StatusPages`; test malformed input and access to another user's data. Add a real readiness check only when there is a consumer that needs one.
- [ ] **Use explicit database migrations when changing persisted task data.** The server currently creates missing tables/columns at startup with Exposed; that is convenient during early development, but it does not provide a versioned migration history for future schema changes.
- [ ] **Improve client configuration and lifecycle.** The app currently uses an in-memory session, so logging in again is required after the process restarts. Add suitable platform-specific session storage if persistent login is wanted. Configure the API base URL per platform: the current `localhost` URL is not generally reachable from an Android emulator or physical phone.
- [ ] **Refactor the task screen when the feature grows.** `HomeView` currently owns screen state, launches repository requests, and displays request errors. Move that orchestration into a lifecycle-aware ViewModel/state holder when adding loading states, scheduling controls, or more screens; avoid a broad architecture rewrite before then.
- [ ] **Share spaces with other users.** Add membership/permission data and define owner/member capabilities. Update every space/task read and write to authorize through membership, then test access for owners, members, and unrelated users.
- [ ] **Add push notifications for Android.** Register and manage device tokens, send notifications when server-side changes may matter, and have the app refresh from the API after receiving a push. Treat push as a refresh hint, not as the source of truth or a guaranteed delivery mechanism.
- [ ] **Build the Android widget.** Decide which task information and quick actions are useful, then define how the widget refreshes and handles expired authentication or unavailable network.
- [ ] **Investigate a Linux/Wayland widget.** Choose the intended desktop environment(s) and determine their supported widget/extension approach before selecting an implementation; Wayland does not provide one universal desktop-widget API.
- [ ] **Revisit the original app plans.** Once the task lifecycle, sharing, and intended client surfaces above are settled, review the original Life Manager ideas and choose the next useful feature instead of carrying forward an unprioritized backlog.

## Database and local development

The server uses an H2 file database at `./data/life_manager`:

```text
jdbc:h2:./data/life_manager;MODE=MYSQL;IGNORECASE=TRUE
```

Startup creates missing tables and columns. It does not create a default user or space: register, log in, create a space, then add tasks. Keep local database files out of source control.

### Run the Android app

```sh
./gradlew :composeApp:assembleDebug
```

### Run the Desktop app

```sh
./gradlew :composeApp:run
```

### Run the server

```sh
./gradlew :server:run
```

The server listens on `0.0.0.0` and uses the configured `SERVER_PORT`.
