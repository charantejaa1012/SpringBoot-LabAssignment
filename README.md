# DevConnect API — Spring Boot Lab 01

Spring Boot REST API for **DevConnect**, a platform connecting developers and collaborative software projects. Built using a clean layered architecture (`Controller` -> `Service` -> `Repository` -> `Model`) with strict DTO boundaries at the API layer.

---

## Student & Project Information

- **Name:** G Charan Teja
- **Roll Number:** 10678
- **Batch:** 2029
- **Group:** A
- **GitHub Repository:** `https://github.com/charantejaa1012/SpringBoot-LabAssignment`
- **Starter Repository:** `https://github.com/ayushsharmasst/DevConnect-2`
- **Java Version:** 17
- **Spring Boot Version:** 4.1.2
- **Database:** PostgreSQL

---

## Setup & Installation

### 1. Prerequisites
- **JDK 17+**
- **PostgreSQL** (running locally on port `5432`, or `5050` depending on your installation)
- **Git** and **Postman** (for API testing)
- Maven Wrapper (`mvnw.cmd` / `./mvnw`) is included in the repository

### 2. Clone the Repository
```bash
git clone https://github.com/charantejaa1012/SpringBoot-LabAssignment.git
cd SpringBoot-LabAssignment
```

### 3. PostgreSQL Database Configuration
Create a PostgreSQL database (for example, `labAssignment` or `devconnecta`):

```sql
CREATE DATABASE "labAssignment";
```

> **Note:** Credentials are never hardcoded or committed (`.env` is excluded via `.gitignore`). Copy `.env.example` to `.env` for local reference or export the environment variables directly before running the app.

| Variable | Default | Description |
| :--- | :--- | :--- |
| `SERVER_PORT` | `8080` | Spring Boot HTTP server port (keep distinct from PostgreSQL port) |
| `DB_URL` | `jdbc:postgresql://localhost:5432/devconnecta` | PostgreSQL JDBC URL (e.g. `jdbc:postgresql://localhost:5050/labAssignment`) |
| `DB_USERNAME` | `devconnect_a` | PostgreSQL username (e.g. `postgres`) |
| `DB_PASSWORD` | *(empty)* | PostgreSQL password (supplied via environment variable) |

#### Windows PowerShell:
```powershell
$env:SERVER_PORT="8080"
$env:DB_URL="jdbc:postgresql://localhost:5432/labAssignment"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
```
*(If your PostgreSQL server listens on a custom port such as `5050`, replace `5432` in `DB_URL` with `5050`.)*

#### macOS / Linux:
```bash
export SERVER_PORT=8080
export DB_URL=jdbc:postgresql://localhost:5432/labAssignment
export DB_USERNAME=postgres
export DB_PASSWORD=your_postgres_password
```

### 4. Seed Sample Skills (Optional, for Skill ID Lookups)
Once the app starts (`spring.jpa.hibernate.ddl-auto=update` creates the tables), seed initial skills if the `skills` table is empty:

```sql
INSERT INTO skills (name, category) VALUES
('React', 'Frontend'),
('PostgreSQL', 'Database'),
('Spring Boot', 'Backend'),
('Java', 'Backend');
```

### 5. Build, Test, and Run
```powershell
# Run tests
.\mvnw.cmd clean test

# Start the application
.\mvnw.cmd spring-boot:run
```
Or on macOS/Linux:
```bash
./mvnw clean test
./mvnw spring-boot:run
```

Verify the server is running: `GET http://localhost:8080/health`

---

## Database Relationships

- **Developer <-> Skill (`@ManyToMany`)**: Joined via `developer_skills(developer_id, skill_id)`. `Developer` owns the relationship.
- **Project <-> Skill (`@ManyToMany`)**: Joined via `project_tech_stack(project_id, skill_id)`. `Project` owns the `techStack` relationship.
- **Developer <-> Project (`@OneToMany` / `@ManyToOne`)**: Each `Project` has a required `owner` (`owner_id` referencing `developers.developer_id`), mapped back by `Developer.projectsOwned`.
- **Developer <-> ProjectMember <-> Project (`@OneToMany` / `@ManyToOne`)**: `ProjectMember` links enrolled developers and projects with a `ProjectMemberRole` (`OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`) and unique constraint `(developer_id, project_id)`.

---

## All API Endpoints

### Health & Status Endpoints

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Basic application health check | `200 OK` |
| `GET` | `/api/v1/status` | Application status, version, and timestamp | `200 OK` |

### Developer Module (`/api/v1/developers`)

| Method | Endpoint | Description | Success Status | Error Statuses |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created` | `400`, `404`, `409` |
| `GET` | `/api/v1/developers` | Retrieve all developers | `200 OK` | — |
| `GET` | `/api/v1/developers/{id}` | Retrieve a developer by ID | `200 OK` | `404` |
| `PUT` | `/api/v1/developers/{id}` | Fully update a developer | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partially update a developer | `200 OK` | `400`, `404`, `409` |
| `GET` | `/api/v1/developers/search?skill=Java` | Search developers by skill(s) (`skill` or `skills`) | `200 OK` | `400` |

### Project Module (`/api/v1/projects`)

| Method | Endpoint | Description | Success Status | Error Statuses |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project | `201 Created` | `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | Retrieve all projects | `200 OK` | — |
| `GET` | `/api/v1/projects/{id}` | Retrieve a project by ID | `200 OK` | `404` |
| `PUT` | `/api/v1/projects/{id}` | Fully update a project | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | Partially update a project | `200 OK` | `400`, `404`, `409` |
| `GET` | `/api/v1/projects/search?skill=Java` | Search projects by skill(s) (`skill` or `skills`) | `200 OK` | `400` |
| `GET` | `/api/v1/projects/developers/{id}` | Retrieve projects belonging to a developer | `200 OK` | `404` |

*(Both `/search` endpoints support single-skill queries like `?skill=Java` and multi-skill queries like `?skills=Java,PostgreSQL`.)*

---

## Postman Collection

The repository includes a ready-to-import Postman v2.1 collection: **[`DevConnect-Lab01.postman_collection.json`](./DevConnect-Lab01.postman_collection.json)**

### How to Use
1. Open **Postman** -> **Import** -> select `DevConnect-Lab01.postman_collection.json`.
2. Collection variables included:
   - `baseUrl`: `http://localhost:8080`
   - `developerId`: automatically captured from `Create Developer (201)`
   - `projectId`: automatically captured from `Create Project (201)`
3. Run the folders in order (`Health` -> `Developers` -> `Projects`) or use **Collection Runner**.

### Requests Included in the Collection
- **Health:**
  - `Health Check` (`GET /health`)
  - `API Status` (`GET /api/v1/status`)
- **Developers:**
  - `Create Developer (201)` (`POST /api/v1/developers`)
  - `Create Duplicate Developer (409)` (`POST /api/v1/developers`)
  - `Get All Developers (200)` (`GET /api/v1/developers`)
  - `Get Developer By ID (200)` (`GET /api/v1/developers/{{developerId}}`)
  - `Get Unknown Developer By ID (404)` (`GET /api/v1/developers/99999`)
  - `Replace Developer PUT (200)` (`PUT /api/v1/developers/{{developerId}}`)
  - `Patch Developer Partial Update (200)` (`PATCH /api/v1/developers/{{developerId}}`)
  - `Patch Developer Explicit Null Required Field (400)` (`PATCH /api/v1/developers/{{developerId}}`)
  - `Search Developers Matching Skill (200)` (`GET /api/v1/developers/search?skill=Java`)
  - `Search Developers Multi-Skill (200)` (`GET /api/v1/developers/search?skills=Java,PostgreSQL`)
  - `Search Developers Non-Matching Skill (200 Empty)` (`GET /api/v1/developers/search?skill=Cobol`)
- **Projects:**
  - `Create Project (201)` (`POST /api/v1/projects`)
  - `Create Duplicate Project For Same Owner (409)` (`POST /api/v1/projects`)
  - `Get All Projects (200)` (`GET /api/v1/projects`)
  - `Get Project By ID (200)` (`GET /api/v1/projects/{{projectId}}`)
  - `Get Unknown Project By ID (404)` (`GET /api/v1/projects/99999`)
  - `Replace Project PUT (200)` (`PUT /api/v1/projects/{{projectId}}`)
  - `Patch Project Partial Update (200)` (`PATCH /api/v1/projects/{{projectId}}`)
  - `Patch Project Explicit Null Required Field (400)` (`PATCH /api/v1/projects/{{projectId}}`)
  - `Search Projects Matching Skill (200)` (`GET /api/v1/projects/search?skill=Java`)
  - `Search Projects Multi-Skill (200)` (`GET /api/v1/projects/search?skills=Java,PostgreSQL`)
  - `Search Projects Non-Matching Skill (200 Empty)` (`GET /api/v1/projects/search?skill=Haskell`)
  - `Get Projects By Developer ID (200)` (`GET /api/v1/projects/developers/{{developerId}}`)
  - `Get Projects By Unknown Developer ID (404)` (`GET /api/v1/projects/developers/99999`)

---

## DTO Contracts

### Developer Request DTOs
- **`CreateDeveloperRequestDTO` (`POST`)**:
  - `name` (`String`, required, 2-100 chars)
  - `email` (`String`, required, valid email, unique)
  - `phoneNumber` (`String`, required, E.164 format e.g. `+919876543210`, unique)
  - `bio` (`String`, required, max 2000 chars)
  - `githubUrl` (`String`, optional URL)
  - `linkedInUrl` (`String`, optional URL)
  - `yearsOfExperience` (`Double`, required, 0-60)
  - `skillIds` (`List<Long>`, optional list of `Skill` IDs)
- **`UpdateDeveloperRequestDTO` (`PUT`)**:
  - Same fields as `CreateDeveloperRequestDTO`. Replaces all permitted fields. Optional fields (`githubUrl`, `linkedInUrl`) sent as `null` are cleared; `skillIds` sent as `null` or `[]` clears existing skills. Preserves `id` and `createdAt`.
- **`PatchDeveloperRequestDTO` (`PATCH`)**:
  - Same fields as `UpdateDeveloperRequestDTO`, tracking whether each key was present in the JSON payload.

### Developer Response DTO (`DeveloperResponseDTO`)
- `id` (`Long`)
- `name` (`String`)
- `email` (`String`)
- `bio` (`String`)
- `yearsOfExperience` (`Double`)
- `githubUrl` (`String`)
- `linkedinUrl` (`String`)
- `skills` (`List<String>` — sorted skill names)
- `activeProjectCount` (`int` — count of projects owned)
- `createdAt` (`LocalDateTime`)
- `updatedAt` (`LocalDateTime`)

*(Server-managed `id`, `createdAt`, `updatedAt` cannot be set by clients, and `phoneNumber` is omitted from responses.)*

### Project Request DTOs
- **`CreateProjectRequestDTO` (`POST`)**:
  - `projectTitle` (`String`, required; unique per owner, case-insensitive)
  - `description` (`String`, required)
  - `ownerId` (`Long`, required `Developer` ID)
  - `techStackSkillIds` (`List<Long>`, optional list of `Skill` IDs)
  - `githubUrl` (`String`, optional)
- **`UpdateProjectRequestDTO` (`PUT`)**:
  - Same fields as `CreateProjectRequestDTO`. Full replacement of all permitted fields; preserves `id` and `createdAt`.
- **`PatchProjectRequestDTO` (`PATCH`)**:
  - Same fields as `UpdateProjectRequestDTO`, tracking field presence in JSON.

### Project Response DTO (`ProjectResponseDTO`)
- `id` (`Long`)
- `projectTitle` (`String`)
- `description` (`String`)
- `githubUrl` (`String`)
- `owner` (`ProjectOwnerDTO`: `{ "id": Long, "name": String, "email": String }`)
- `techStack` (`List<String>` — sorted skill names)
- `createdAt` (`LocalDateTime`)

---

## PATCH Null-Handling Policy

`PatchDeveloperRequestDTO` and `PatchProjectRequestDTO` track field presence in their setters so omitted JSON keys are distinguished from keys explicitly set to `null`:

1. **Omitted fields** (`"field"` not present in JSON): **left unchanged** on the existing entity.
2. **Explicit `null` on optional/nullable fields** (`githubUrl`, `linkedInUrl`, `yearsOfExperience`): **clears** the field (sets it to `null`).
3. **Explicit `null` or `[]` on skill lists** (`skillIds`, `techStackSkillIds`): **clears** the associated skills collection.
4. **Explicit `null` (or blank string) on required non-nullable fields** (`name`, `email`, `phoneNumber`, `bio`, `projectTitle`, `description`, `ownerId`): rejected with **`400 Bad Request`** to preserve database integrity.

---

## Example Requests & Responses

### Create Developer (`POST /api/v1/developers`)
Request:
```json
{
  "name": "Alice Sharma",
  "email": "alice@example.com",
  "phoneNumber": "+919876543210",
  "bio": "Backend engineer specializing in Java and Spring Boot",
  "githubUrl": "https://github.com/alicesharma",
  "linkedInUrl": "https://linkedin.com/in/alicesharma",
  "yearsOfExperience": 3.5,
  "skillIds": [3, 4]
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "name": "Alice Sharma",
  "email": "alice@example.com",
  "bio": "Backend engineer specializing in Java and Spring Boot",
  "yearsOfExperience": 3.5,
  "githubUrl": "https://github.com/alicesharma",
  "linkedinUrl": "https://linkedin.com/in/alicesharma",
  "skills": ["Java", "Spring Boot"],
  "activeProjectCount": 0,
  "createdAt": "2026-12-17T16:20:00",
  "updatedAt": "2026-12-17T16:20:00"
}
```

### Partial Update Project (`PATCH /api/v1/projects/1`)
Request:
```json
{
  "description": "Updated collaboration platform for Spring Boot learners",
  "githubUrl": null
}
```
Response (`200 OK`):
```json
{
  "id": 1,
  "projectTitle": "DevConnect Portal",
  "description": "Updated collaboration platform for Spring Boot learners",
  "githubUrl": null,
  "owner": {
    "id": 1,
    "name": "Alice Sharma",
    "email": "alice@example.com"
  },
  "techStack": ["Java", "PostgreSQL"],
  "createdAt": "2026-12-17T16:22:00"
}
```

---

## Verification Status

- **Maven Test Suite (`.\mvnw.cmd clean test`):** 20 tests run, 0 failures, 0 errors (`DevConnectApplicationTests`, `DeveloperControllerTest`, `ProjectControllerTest`, `DeveloperServiceImplTest`, `ProjectServiceImplTest`) against PostgreSQL 19.
- **Live End-to-End API & Restart Persistence Checks:** Verified all Developer and Project endpoints (`POST`, `GET` all, `GET` by ID, `PUT`, `PATCH` omitted vs explicit `null`, skill search matching/non-matching, projects by developer ID, `404`/`409`/`400` error cases) and confirmed PostgreSQL persistence across an application restart.
