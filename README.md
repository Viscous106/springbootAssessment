# DevConnect - Spring Boot Lab 01 (Group A)

Spring Boot REST API for managing **Developers** and **Projects** with PostgreSQL, Spring Data JPA, and request/response DTOs.

- **Group:** Group A (`ayushsharmasst/DevConnect-2` starter structure)
- **Java:** 17
- **Framework:** Spring Boot 4.1.2 (Spring Web MVC + Spring Data JPA + PostgreSQL)

---

## Local Database Setup

No credentials are committed to `application.properties`. Configure a local PostgreSQL database (`devconnecta`) and supply the password via environment variable or a gitignored `application-local.properties` file:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/devconnecta
export SPRING_DATASOURCE_USERNAME=devconnect_a
export SPRING_DATASOURCE_PASSWORD=<your-local-password>
./mvnw spring-boot:run
```

Or run with the `local` Spring profile if `src/main/resources/application-local.properties` is configured locally:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Run tests:

```bash
SPRING_DATASOURCE_PASSWORD=<your-local-password> ./mvnw test
```

---

## API Endpoints

### Health
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/health` | Returns backend health message |
| `GET` | `/api/v1/status` | Returns service status and timestamp |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Status | Description |
|---|---|---|---|
| `POST` | `/api/v1/developers` | `201 Created` / `409 Conflict` | Create developer profile |
| `GET` | `/api/v1/developers` | `200 OK` | List all developers |
| `GET` | `/api/v1/developers/{id}` | `200 OK` / `404 Not Found` | Get developer by ID |
| `PUT` | `/api/v1/developers/{id}` | `200 OK` / `404` / `409` | Full update of developer |
| `PATCH` | `/api/v1/developers/{id}` | `200 OK` / `404` / `409` | Partial update of developer |
| `GET` | `/api/v1/developers/search?skill=...` | `200 OK` | Search developers by skill (case-insensitive) |
| `GET` | `/api/v1/developers/{id}/projects` | `200 OK` / `404 Not Found` | List projects owned by developer |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Status | Description |
|---|---|---|---|
| `POST` | `/api/v1/projects` | `201 Created` / `404 Not Found` | Create project linked to an existing owner |
| `GET` | `/api/v1/projects` | `200 OK` | List all projects |
| `GET` | `/api/v1/projects/{id}` | `200 OK` / `404 Not Found` | Get project by ID |
| `PUT` | `/api/v1/projects/{id}` | `200 OK` / `404 Not Found` | Full update of project |
| `PATCH` | `/api/v1/projects/{id}` | `200 OK` / `404 Not Found` | Partial update of project |
| `GET` | `/api/v1/projects/search?skill=...` | `200 OK` | Search projects by tech stack skill (case-insensitive) |
| `GET` | `/api/v1/projects/developers/{id}` | `200 OK` / `404 Not Found` | List projects owned by developer |

---

## DTO Contracts & PUT vs PATCH Behavior

### Developer DTOs
- **Create (`CreateDeveloperRequestDTO`) & Full Update (`UpdateDeveloperRequestDTO`):**
  - Required: `name`, `email`, `phoneNumber`, `bio`
  - Optional: `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills` (`List<String>`)
- **Partial Update (`PatchDeveloperRequestDTO`):**
  - All fields optional (`name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills`)
- **Response (`DeveloperResponseDTO`):**
  - `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills`, `activeProjectCount`, `createdAt`, `updatedAt`

### Project DTOs
- **Create (`CreateProjectRequestDTO`) & Full Update (`UpdateProjectRequestDTO`):**
  - Required: `projectTitle`, `description`, `ownerId`
  - Optional: `githubUrl`, `techStack` (`List<String>`)
- **Partial Update (`PatchProjectRequestDTO`):**
  - All fields optional (`projectTitle`, `description`, `githubUrl`, `ownerId`, `techStack`)
- **Response (`ProjectResponseDTO`):**
  - `id`, `projectTitle`, `description`, `githubUrl`, `ownerId`, `ownerName`, `techStack`, `createdAt`, `updatedAt`

### Update Rules
- **Server-controlled fields:** `id`, `createdAt`, and `updatedAt` are never accepted from request DTOs and `createdAt` is preserved on `PUT`/`PATCH`.
- **PUT (full update):** Replaces all editable fields (including optional fields and `skills`/`techStack`). Omitting optional fields clears them.
- **PATCH (partial update):** Updates only non-null fields provided in the request. Omitted fields and explicit `null` values are ignored so existing values remain unchanged.

---

## Verification Checklist

Import `DevConnect_Lab01.postman_collection.json` into Postman (with `baseUrl = http://localhost:8080`) to run the complete request checklist.

Last verified on **2026-12-18** against a fresh local PostgreSQL 16 database (`devconnecta`), Java 21, Spring Boot 4.1.2:

1. **Automated tests:** `SPRING_DATASOURCE_PASSWORD=<your-local-password> ./mvnw test` → 9 tests, 0 failures (unit tests, MockMvc controller test, and a Spring Boot context load against PostgreSQL).
2. **Developer & Project CRUD:** Ran the full Postman collection in order. `POST` returned `201`; `GET` all, `GET /{id}`, `PUT` and `PATCH` returned `200`.
   - Developer 1 after `PUT` + `PATCH {"bio": ...}`: `bio` changed, while `name`, `email` and `skills` (`["Java","PostgreSQL"]` from the PUT) were unchanged.
   - Project 1 after `PUT` + `PATCH {"description": ...}`: `projectTitle` kept the PUT value (`DevConnect v2`) and only `description` changed.
   - After the updates, `updatedAt` is later than `createdAt` and `createdAt` keeps its original value.
3. **Search & relationship:**
   - `GET /api/v1/developers/search?skill=java` (lowercase) → `200`, one developer.
   - `GET /api/v1/projects/search?skill=POSTGRESQL` (uppercase) → `200`, matching project.
   - `GET /api/v1/projects/search?skill=Rust` → `200` with `[]`.
   - `GET /api/v1/projects/developers/1` and `GET /api/v1/developers/1/projects` → `200`, the developer's owned project. Skill rows are stored once each (no duplicates).
4. **Errors & conflicts:**
   - `GET /api/v1/developers/999`, `/api/v1/projects/999`, `/api/v1/projects/developers/999` → `404`.
   - `POST /api/v1/developers` with an existing email → `409`.
   - `POST /api/v1/projects` with an unknown `ownerId` → `404`.
5. **Persistence:** Restarted the application and re-fetched `/api/v1/developers/1` and `/api/v1/projects/1`; the responses were identical to the pre-restart ones, and the rows were confirmed directly in PostgreSQL with `psql`.
6. **Response shape:** All responses are DTOs: related records appear as `ownerId`/`ownerName`, skill-name lists, and `activeProjectCount`. There are no nested entities or recursive relationships.

---

## Incomplete Work & Assumptions

All required Lab 01 endpoints for both modules are implemented end to end with JPA persistence; there is no known incomplete work. Assumptions and deliberate departures from the starter:

- **Projects by developer** uses the `Project.owner` relationship (projects a developer *owns*). `ProjectMember` rows are not created or queried, because no membership endpoints are part of this lab.
- **Empty results** return `200 OK` with `[]` (the starter returned `404` for empty lists); `404` is reserved for a missing developer/project ID.
- **Out of scope per the lab brief:** Bean Validation annotations and the starter's unused `ErrorResponseDTO` (global exception handling) were removed; required-field checks are done in the service layer and return `400 Bad Request`. The starter's unused, commented-out `DeveloperPrimaryKey` embeddable was also removed.
- **Entity fixes:** `ProjectMember.developer`/`project` were changed from `@ManyToMany` to `@ManyToOne` (`@ManyToMany` on a single-valued field is invalid and stops Hibernate from starting), and `Project` gained an `updatedAt` timestamp.
- **Skills:** unknown skill names in `skills`/`techStack` are created on the fly (category `General`); matching is case-insensitive and duplicates in a request are ignored.
