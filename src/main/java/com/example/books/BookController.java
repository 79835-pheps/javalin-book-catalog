package com.example.books;

import io.javalin.http.Context;

/**
 * Handler (controller) layer: reads the HTTP request, validates input,
 * calls the service and writes the HTTP response. No SQL here.
 */
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    // GET /api/books   or   GET /api/books?author=bloch
    public void getAll(Context ctx) {
        ctx.json(service.list(ctx.queryParam("author")));
    }

    // GET /api/books/{id}
    public void getOne(Context ctx) {
        long id = ctx.pathParamAsClass("id", Long.class).get();   // "abc" -> 400 automatically
        ctx.json(service.get(id));
    }

    // POST /api/books
    public void create(Context ctx) {
        BookRequest req = validBody(ctx);
        ctx.status(201).json(service.create(req));
    }

    // PUT /api/books/{id}
    public void update(Context ctx) {
        long id = ctx.pathParamAsClass("id", Long.class).get();
        ctx.json(service.update(id, validBody(ctx)));
    }

    // DELETE /api/books/{id}
    public void delete(Context ctx) {
        long id = ctx.pathParamAsClass("id", Long.class).get();
        service.delete(id);
        ctx.status(204);
    }

    /** DTO validation: if a check fails, Javalin throws ValidationException -> 400 with the messages. */
    private static BookRequest validBody(Context ctx) {
        return ctx.bodyValidator(BookRequest.class)
                .check(b -> b.title() != null && !b.title().isBlank(), "title is required")
                .check(b -> b.author() != null && !b.author().isBlank(), "author is required")
                .check(b -> b.year() == null || (b.year() >= 1450 && b.year() <= 2100),
                        "year must be between 1450 and 2100")
                .get();
    }
}
