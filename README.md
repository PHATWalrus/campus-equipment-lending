# Campus Equipment Lending

Lab 02 REST API for campus lending desks and the physical equipment units they manage. Every listing has one owning desk. A desk can own multiple listings.

## Run locally

Install JDK 17 and Maven 3.6.3 or newer, then run the application from this directory.

```sh
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. Spring Boot 3.5.16 uses the local H2 database at `data/campus-equipment-lending.mv.db`. Hibernate updates the schema at startup. Start the app from the same directory after stopping it to reuse the database. The Maven test suite uses its own in-memory H2 database.

## API

| Method | Profiles | Equipment listings |
| --- | --- | --- |
| POST | `/api/profiles` | `/api/listings` |
| GET | `/api/profiles` | `/api/listings` |
| GET | `/api/profiles/{id}` | `/api/listings/{id}` |
| PUT | `/api/profiles/{id}` | `/api/listings/{id}` |
| PATCH | `/api/profiles/{id}` | `/api/listings/{id}` |
| GET | `/api/profiles/search?tag=media` | `/api/listings/search?tag=camera` |
| GET | | `/api/listings/by-owner/{ownerId}` |

Create requests return 201 with a response DTO and a `Location` header. Reads and updates return 200. Lists and searches return arrays, including `[]` when there are no matches. A missing record or owner returns 404. Invalid input returns 400, and a contact email already in use returns 409.

For example, create the sample desk and use its returned `id` as `ownerId` when creating the camera. The listing example assumes the desk received ID 1.

```sh
curl -i http://localhost:8080/api/profiles \
  -H 'Content-Type: application/json' \
  -d '{"deskName":"Media Lab Lending Desk","email":"media-desk@example.test","equipmentSummary":"Camera and audio equipment","tags":["media"]}'

curl -i http://localhost:8080/api/listings \
  -H 'Content-Type: application/json' \
  -d '{"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}'

curl 'http://localhost:8080/api/profiles/search?tag=MEDIA'
curl 'http://localhost:8080/api/listings/search?tag=CAMERA'
curl 'http://localhost:8080/api/listings/by-owner/1'
```

## DTO and persistence decisions

- A profile contains `deskName`, `email`, `equipmentSummary`, and `tags`. A listing contains `assetName`, `description`, `tags`, and `ownerId`. Responses add the generated numeric `id`. The listing stores a required JPA many-to-one relationship and returns the owner's ID.
- Create and replace use separate DTOs with every editable field required. PUT retains the generated ID. PATCH uses a separate DTO and applies only fields present in the request. An explicit `null` returns 400. To clear tags, send `{"tags":[]}`.
- Tags are nonblank strings stored as sets. Search matches the entire tag, ignores case, and returns each matching record once. A stored email is lowercase and a database uniqueness constraint protects it.

## Verification

All three API integration tests passed with `mvn verify` on JDK 17. They cover creation, reads, updates, complete case-insensitive tags, owner queries, validation, conflicts, and missing records.

A local run of the packaged app verified that the profile, listing, and owner relationship survived a JVM restart using the default file-backed database. Eight concurrent create requests for the same normalized email returned one 201 and seven 409 responses.

Follow [the HTTP request checklist](requests.http) to repeat the checks.
