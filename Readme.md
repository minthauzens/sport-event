# Sport Events CRUD REST API

This project is a practical Java developer task: a CRUD REST API for managing sport events. Built with **Java** and **Spring Boot**, it supports event creation, querying, status changes, and live updates. Storage - H2 database.

## Features

- **Create** a sport event
- **List** events (filter by status/sport type)
- **Get** event by ID
- **Change** event status (with restrictions)
- **Subscribe** to event updates

## Event Model

| Field      | Type    | Description                            |
|------------|---------|----------------------------------------|
| id         | Long    | Unique identifier                      |
| name       | String  | Event name                             |
| sport      | String  | Sport type (football, hockey, etc)     |
| status     | Enum    | inactive, active, finished             |
| startTime  | Date    | Event start time (start_time in json)  |

### Status Change Rules

- `inactive` → `active` (only if `start_time` is in the future)
- `active` → `finished`
- Cannot change `finished` to any other status
- Cannot change `inactive` directly to `finished`

## Getting Started

### Prerequisites

- [Docker](https://www.docker.com/)
- [Make](https://www.gnu.org/software/make/)
- Java 21+ (for local development)

### Setup

1. **Clone the repository**
    ```sh
    git clone <repo-url>
    cd <project-directory>
    ```

2. **Configure environment variables**

    Create a `.env` file in the project root:
    ```env
    CONTAINER_NAME_PREFIX=sport-event
    PATH_TO_PROJECT=/app
    ```

3. **Build and start the container**
    ```sh
    docker-compose up --build -d
    ```

4. **Run the Spring Boot app**
    ```sh
    make run
    ```

### Useful Makefile Commands

- `make build` — Build the application
- `make test` — Run tests
- `make shell` — Open a shell in the container
- `make logs` — View application logs

### API Endpoints

| Method | Endpoint                | Description                               |
|--------|-------------------------|-------------------------------------------|
| POST   | `/sport-events`               | Create a new event                  |
| GET    | `/sport-events`               | List events (filter by status/sport)|
| GET    | `/sport-events/{id}`          | Get event by ID                     |
| PATCH  | `/sport-events/{id}/status`   | Change event status                 |
| GET    | `/sport-events/subscribe`     | Subscribe to event updates          |

## Testing

Run tests inside the container:
```sh
make test
```

## Notes

- Storage is H2.
- Status change restrictions are enforced by the API.
- For live updates, use the subscribe endpoint (e.g., SSE or WebSocket).

