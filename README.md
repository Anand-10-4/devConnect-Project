# DevConnect API

Spring Boot REST API for the Developer and Project modules using PostgreSQL and Spring Data JPA.

Group: Group B (`com.devconnect.DevConnect`)

## Setup

1. Create the database and user in PostgreSQL:

```sql
CREATE USER devconnect_b WITH PASSWORD 'your_password';
CREATE DATABASE devconnectb OWNER devconnect_b;
GRANT ALL PRIVILEGES ON DATABASE devconnectb TO devconnect_b;
```

2. Create `.env` from `.env.example` and add your local database password:

```bash
cp .env.example .env
```

3. Run the application:

```bash
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

## Endpoints

### Health
- `GET /health`
- `GET /api/v1/status`

### Developers (`/api/v1/developers`)
- `POST /api/v1/developers` - create developer (`201`, `400`, `409`)
- `GET /api/v1/developers` - list all developers (`200`, `204`)
- `GET /api/v1/developers/{id}` - get developer by id (`200`, `404`)
- `PUT /api/v1/developers/{id}` - full update (`200`, `400`, `404`, `409`)
- `PATCH /api/v1/developers/{id}` - partial update (`200`, `400`, `404`, `409`)
- `GET /api/v1/developers/search?skill=...&name=...` - search by skill and optional name (`200`, `204`, `400`)
- `GET /api/v1/developers/{id}/projects` - list projects owned by or containing the developer (`200`, `204`, `404`)

### Projects (`/api/v1/projects`)
- `POST /api/v1/projects` - create project (`201`, `400`, `404`, `409`)
- `GET /api/v1/projects` - list all projects (`200`, `204`)
- `GET /api/v1/projects/{id}` - get project by id (`200`, `404`)
- `PUT /api/v1/projects/{id}` - full update (`200`, `400`, `404`, `409`)
- `PATCH /api/v1/projects/{id}` - partial update (`200`, `400`, `404`, `409`)
- `GET /api/v1/projects/search?skill=...` - search projects by owner or member skill (`200`, `204`, `400`)
- `GET /api/v1/projects/developer/{developerId}` - list projects for a developer (`200`, `204`, `404`)

## Request and Response Fields

### Developer
- Request (`CreateDeveloperRequestDTO`, `UpdateDeveloperRequestDTO`): `name`, `email`, `phoneNumber`, `bio` (required), `city`, `skills` (list of skill names), `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`.
- Partial update (`PatchDeveloperRequestDTO`): omitted fields remain unchanged; explicit `null` clears optional fields (`city`, `skills`, `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`) and returns `400` on required fields (`name`, `email`, `phoneNumber`, `bio`).
- Response (`DeveloperResponseDTO`): `developerId`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills`, `linkedInUrl`, `gitHubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.

### Project
- Request (`CreateProjectRequestDTO`, `UpdateProjectRequestDTO`): `title`, `description`, `ownerId` (required), `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `members` (`developerId`, `memberRole` from `OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`).
- Partial update (`PatchProjectRequestDTO`): omitted fields remain unchanged; explicit `null` on `members` clears all members and returns `400` on required fields (`title`, `description`, `status`, `ownerId`).
- Response (`ProjectResponseDTO`): `projectId`, `title`, `description`, `status`, `owner` (`developerId`, `name`, `email`, `skills`), `members` (`developerId`, `developerName`, `developerEmail`, `memberRole`, `joinedAt`), `createdAt`, `updatedAt`.

## Verification

- Verified CRUD, `PUT`, `PATCH`, skill search, projects-by-developer lookup, `404` unknown IDs, and `409` duplicate checks with integration tests (`./mvnw test`) and `DevConnect_Lab01.postman_collection.json`.
- Confirmed persistence in PostgreSQL across server restarts.
