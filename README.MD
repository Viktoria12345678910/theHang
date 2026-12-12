Here is a ready-to-use `README.md` for **theHang** that you can drop into the root of your project and adjust for any endpoint paths or field names that differ in your final code.

```markdown
# theHang

Backend service for **theHang**, a multiplayer 3D hangout space (rooms, parks, cafes) built with **Spring Boot**, **WebSocket (STOMP)**, and **Spring Data JPA**. It supports guest sessions alongside persistent profiles, room customization, furniture placement, friend questionnaires, and role-based access.

## Features

- **Real-Time Multiplayer Rooms (STOMP over WebSocket):** Room-scoped movement, room switching, initial room occupant snapshots, and automatic disconnect cleanup.
- **Guest & Registered Profiles:** Fast guest entry by nickname and avatar customization, plus persistent profiles stored in a relational database.
- **Persistent World & Social Data:** Rooms, wall colours, furniture items, avatar accessories, and friend questionnaires (forms, questions, and answers) exposed via REST APIs and mapped to DTO records.
- **Querying & Validation:** Pagination, multi-field filtering, multi-column sorting, bean/custom validation, and role enforcement (`USER`, `MODERATOR`, `ADMIN`).
- **Deployment Flexibility:** Configured via `application.yaml` for local/self-hosted or centralized/global setups.

## Tech Stack

- **Java 17** & **Spring Boot** (Web, WebSocket/STOMP, Data JPA, Validation)
- **Maven**
- **OpenAPI / Swagger UI** (`springdoc-openapi`) for REST endpoint inspection
- **Database:** Configurable via `application.yaml` (e.g., H2 for local/self-hosted runs, PostgreSQL for global runs)

## Running the Project

1. Configure your database and server properties in `src/main/resources/application.yaml`.
2. Run tests:
   ```bash
   mvn test
3. Start the application:
mvn spring-boot:run

## API & Documentation

* **Swagger UI:** `http://localhost:8080/swagger-ui/index.html` (`/` redirects here)
* **OpenAPI Spec (JSON):** `http://localhost:8080/v3/api-docs`

### REST Overview

REST endpoints handle persistent resources and management actions:

* **Users & Roles:** Profiles and role management (`USER`, `MODERATOR`, `ADMIN` — with instance limits of 1 admin and up to 10 moderators).
* **Rooms & Furniture:** Room details, wall colour updates, and furniture items (`type`, `colour`, `x`, `y`, `z`, `rotation`).
* **Accessories:** Avatar customization items.
* **Forms, Questions & Answers:** Friend questionnaires and submitted answers.

Paginated list endpoints accept standard query parameters such as `page`, `size`, and `sort` (e.g., `?page=0&size=10&sort=id,desc`), along with filter parameters where supported.

## WebSocket / STOMP Protocol

* **STOMP Endpoint:** `/ws`
* **Application Destination Prefix:** `/app`
* **Room Broadcast Topic:** `/topic/room/{roomId}`
* **User Snapshot Queue:** `/user/queue/room-snapshot`

### Client -> Server (`/app/...`)

* `/app/room/{roomId}/join` — join a room with nickname and avatar configuration.
* `/app/room/{roomId}/move` — send updated position and rotation (`x`, `y`, `z`, `rotation`) while in `roomId`.
* `/app/room/switch` — switch to `targetRoom`, leaving the previous room and joining the new one.

### Server -> Client

* `/topic/room/{roomId}` — broadcasts room events (`JOIN`, `MOVE`, `SWITCH_ROOM`, `LEAVE`), including automatic `LEAVE` broadcasts on `SessionDisconnectEvent`.
* `/user/queue/room-snapshot` — delivers a `SNAPSHOT` of current room occupants when entering or switching rooms.

## Architecture Notes

* **Persistent State vs. Live Sessions:** JPA entities (`UserProfile`, `Room`, `Furniture`, `Accessory`, `Form`, `Question`, `Answer`) and DTO `record`s represent persisted application data, while `RoomService` tracks active `Player` session state (session ID, current room, home room, coordinates, rotation, avatar state) in memory for low-latency updates.
* **Project Structure:** Organized into `config`, `controller`, `dto`, `model`, `repository`, and `service` packages under `com.example.theHang`.

```
