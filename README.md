# Film Festival Submission Portal

Spring Boot REST API for filmmakers and their film entries.

## Setup and Database

1. Create a PostgreSQL database named `film_festival_submission_portal`.
2. Update `src/main/resources/application.properties` if your PostgreSQL username or password differs from `postgres` / `postgres`.
3. Run the application:

```bash
./mvnw spring-boot:run
```

Hibernate creates and updates the database tables automatically (`spring.jpa.hibernate.ddl-auto=update`).

Run tests with:

```bash
./mvnw test
```

## Endpoints

| Method | Endpoint |
| --- | --- |
| POST | `/api/profiles` |
| GET | `/api/profiles` |
| GET | `/api/profiles/{id}` |
| PUT | `/api/profiles/{id}` |
| PATCH | `/api/profiles/{id}` |
| GET | `/api/profiles/search?tag=documentary` |
| POST | `/api/listings` |
| GET | `/api/listings` |
| GET | `/api/listings/{id}` |
| PUT | `/api/listings/{id}` |
| PATCH | `/api/listings/{id}` |
| GET | `/api/listings/search?tag=short-film` |
| GET | `/api/listings/by-owner/{ownerId}` |

## Endpoint Examples

Create a filmmaker profile (`POST /api/profiles`):

```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Create a film entry (`POST /api/listings`):

```json
{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

Patch a listing (`PATCH /api/listings/1`):

```json
{
  "title": "Night Market Updated"
}
```

## DTO Decisions

- Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs are used for both `FilmmakerProfile` and `FilmEntry`.
- Entities are kept in the repository and service layers; controllers only accept and return DTOs.
- `POST` and `PUT` require all editable fields to be non-blank/non-empty.
- `PATCH` updates only non-null fields. Both omitted fields and explicit `null` values in JSON are ignored, preserving existing values. Blank strings or empty tag sets return `400 Bad Request`.
- Tags are trimmed, normalized to lowercase, and searched case-insensitively.
- `409 Conflict` is returned for duplicate contact emails (case-insensitive), `404 Not Found` for missing records or owners, and `400 Bad Request` for invalid input.

## Request Checklist

- Create, list, retrieve, replace, patch, and tag-search both `FilmmakerProfile` and `FilmEntry`.
- Verify patching one field preserves the remaining fields (and explicit `null` leaves fields unchanged).
- Verify mixed-case tag search returns matching records once, and unmatched searches return `[]`.
- Verify invalid input returns `400`, missing profile/listing/owner returns `404`, and duplicate email returns `409`.
- Verify `GET /api/listings/by-owner/{ownerId}` returns `200` for an existing owner and `404` for an unknown owner.
- Restart the application and verify saved records remain in PostgreSQL.

## Verification

Automated integration tests in `FilmFestivalSubmissionPortalApiTests` verify creating Mira Sen and Night Market, listing, retrieving, replacing, patching (with explicit `null` and field preservation), mixed-case tag searches, empty search results, `by-owner` lookups, `400` validation errors, `404` missing record/owner errors, and `409` duplicate email errors.
