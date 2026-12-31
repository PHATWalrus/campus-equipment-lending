# Campus Equipment Lending

Labs 02 and 03 REST API for campus lending desks and the physical equipment units they manage. Every listing has one owning desk. A desk can own multiple listings.

The `lab-02-final` tag contains the array-based API. The `lab-03-final` tag adds validation, pagination, and common error responses to the same project.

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

Create requests return 201 with a response DTO and a `Location` header. Reads and updates return 200. Collection routes return a page object with the matching DTOs in `content`. A missing record or owner returns 404. Invalid input returns 400, and a contact email already in use returns 409.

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
- Create and replace use separate DTOs with every editable field required. PUT retains the generated ID. PATCH uses a separate DTO and applies only fields present in the request. An explicit `null` returns 400. To clear tags, send `{"tags":[]}`. An empty object `{}` leaves the record as it is.
- The API trims text. Names must have 2–100 characters, and summaries and descriptions must have 5–1000. Emails must have a valid format and at most 254 characters. A tags array can contain 0–10 nonblank strings of 1–40 characters each. Listing owner IDs must be positive.
- Tags are nonblank strings stored as sets. Search matches the entire tag, ignores case, and returns each matching record once. A stored email is lowercase and a database uniqueness constraint protects it.

## Pages and errors

All five collection routes accept `page` (default `0`) and `size` (default `10`, from `1` to `100`). They sort by generated ID in ascending order. Search also requires a complete `tag`. For example, `GET /api/listings/search?tag=camera&page=0&size=1` could return this page.

```json
{
  "content": [
    {
      "id": 1,
      "assetName": "Camera CAM-014",
      "description": "Mirrorless camera kit with battery and bag",
      "tags": ["camera"],
      "ownerId": 1
    }
  ],
  "page": 0,
  "size": 1,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

A page beyond the last result has empty content and retains the matching totals. With zero matches, both flags are true. An unknown owner returns 404.

Errors contain `status`, `message`, `path`, and an `errors` map. Invalid fields appear as keys in `errors`. Other errors use an empty map. An unexpected failure is logged on the server and returns `500` with the message `Internal server error`.

## Verification

Run `mvn verify` on Java 17 for the JPA and HTTP integration tests. The suite covers both resources, all five paginated routes, older padded tags, malformed and invalid requests, conflicts, and a simulated server failure.

A local HTTP check created a profile and listing in Lab 02, then opened the same H2 database with Lab 03. Lab 03 read both records and the owner relationship, rejected an invalid PATCH, and retained a valid PATCH after its next restart.

Use [requests.http](requests.http) or the [Lab 03 HTTP checklist](LAB03_HTTP_CHECKS.md) to repeat the API and restart checks.

## References

- [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)
- [Spring MVC request validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)
- [Spring Data JPA query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)
