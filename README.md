# A14 – Javalin: a minimal Java framework for REST APIs

Technical presentation – Team Project IT

## Links

| Material | Link |
|---|---|
| GitHub repository | https://github.com/78879commits/javalin-book-catalog |
| YouTube recording (unlisted) | https://youtu.be/ybrEYTY24-w|
| PowerPoint presentation (.pptx, with speaker notes) | https://github.com/78879commits/javalin-book-catalog/blob/7f4285259fae43963307e61e1e7a4b7695edd805/79835and78879javalin.pptx |

## Authors and individual contributions

| Author | Student ID | Contribution |
|---|---|---|
| Mbongeni Franklyn Ngwenya | 78879 | Introduction, Javalin vs Spring Boot, modules 1–4 (Maven project, starting the server, Context and handlers, JSON with Jackson), end-to-end request walkthrough, conclusions. Example application: project setup, routes, controller. |
| Phephiswayinkhosi Nomfundo Nkhatimulo Shongwe | 79835 | Modules 5–9 (DTO validation, error handling, layered design, JDBC and connections, testing and packaging). Example application: service, repository, database, tests. |

## Contents of the presentation

1. What Javalin is and how it compares to Spring Boot
2. Module 1 – Creating a Maven project
3. Module 2 – Starting the Javalin server
4. Module 3 – The HTTP Context and route handlers, the request life cycle
5. Module 4 – JSON serialization with Jackson
6. Module 5 – DTO validation
7. Module 6 – Error handlers and status codes
8. Module 7 – Raw handler vs layered design, wiring layers by hand
9. Module 8 – JDBC and connection management, prepared statements
10. Module 9 – Testing with JavalinTest and packaging a runnable jar
11. Putting it together: one POST request end to end
12. When to choose Javalin, key takeaways

## Architecture

![Architecture](doc/architecture.png)

## Use of AI

As allowed by the assignment rules, AI tools were used to help prepare the slides, the example source code, the speaker notes and the narration of the recording.

## What this repo contains

A small **book catalogue REST API** used for the code examples in the presentation.
It is built the "Javalin way": no annotations, no dependency injection and no ORM.
Every object is created by hand, and the database is reached with plain JDBC and SQL.

| Module from the presentation | Where to find it |
|---|---|
| 1. Maven project | `pom.xml` |
| 2. Starting the server | `App.main()` |
| 3. Context and route handlers | `App.create()`, `BookController` |
| 4. JSON with Jackson | `ctx.json(...)`, `Book` and `BookRequest` records |
| 5. DTO validation | `BookController.validBody()` |
| 6. Error handlers | `App.create()` (`config.routes.exception`), `NotFoundResponse` in `BookService` |
| 7. Layers built by hand | `BookController` → `BookService` → `BookRepository`; compare with `RawApp` |
| 8. JDBC and connections | `Database`, `BookRepository` |
| 9. Tests and packaging | `BookApiTest`, `maven-shade-plugin` in `pom.xml` |

## Requirements

- Java 17 or newer
- Maven 3.9+

## Run it

```bash
mvn test                                    # run the API tests
mvn package                                 # build target/javalin-book-catalog-1.0.0.jar
java -jar target/javalin-book-catalog-1.0.0.jar
```

The server starts on **http://localhost:7070** (set the `PORT` environment variable to change it).
The database is an in-memory H2 database, so there is nothing to install. It is filled with 3 sample books at start-up.

## API

| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/health` | 200 | |
| GET | `/api/books?author=…` | 200, list | |
| GET | `/api/books/{id}` | 200, book | 400 bad id, 404 not found |
| POST | `/api/books` | 201, created book | 400 validation |
| PUT | `/api/books/{id}` | 200, updated book | 400, 404 |
| DELETE | `/api/books/{id}` | 204 | 404 |

Validation rules: `title` and `author` are required; `year` is optional but must be between 1450 and 2100.

### Examples

```bash
curl http://localhost:7070/api/books
curl "http://localhost:7070/api/books?author=bloch"
curl -i -X POST http://localhost:7070/api/books \
     -H "Content-Type: application/json" \
     -d '{"title":"Refactoring","author":"Martin Fowler","year":2018}'
curl -i -X DELETE http://localhost:7070/api/books/2
```

All requests are also in `requests.http` (runnable from IntelliJ or the VS Code REST Client extension).

## The "raw" version

`RawApp.java` does the same lookup with SQL, validation and HTTP all inside one handler.
It is there only to compare with the layered version in the presentation.
Run its `main` method and open http://localhost:7071/raw/books/1.

## References

- Javalin documentation: https://javalin.io/documentation
- Javalin 7 release notes: https://javalin.io/news/javalin-7.0.0-stable.html
- Javalin testing tutorial: https://javalin.io/tutorials/testing
Javalin-book-catalog
