package com.example.books;

import io.javalin.Javalin;

import java.util.Map;

/**
 * Entry point. Javalin has no dependency injection, so this is where we
 * build every object ourselves with "new" and wire them together.
 */
public class App {

    public static Javalin create(String jdbcUrl) {
        // 1. Manual wiring: database -> repository -> service -> controller
        Database db = new Database(jdbcUrl);
        db.init();
        BookRepository repository = new BookRepository(db);
        BookService service = new BookService(repository);
        BookController books = new BookController(service);

        // 2. Configure Javalin: routes, filters and error handling
        return Javalin.create(config -> {
            config.routes.before(ctx -> System.out.println(ctx.method() + " " + ctx.path()));

            config.routes.get("/health", ctx -> ctx.json(Map.of("status", "ok")));

            config.routes.get("/api/books", books::getAll);
            config.routes.post("/api/books", books::create);
            config.routes.get("/api/books/{id}", books::getOne);
            config.routes.put("/api/books/{id}", books::update);
            config.routes.delete("/api/books/{id}", books::delete);

            // Error handler: map our own exception type to a clean JSON 500, never a stack trace.
            // (NotFoundResponse -> 404 and ValidationException -> 400 are handled by Javalin itself.)
            config.routes.exception(DatabaseException.class, (e, ctx) -> {
                e.printStackTrace();
                ctx.status(500).json(Map.of("error", "Database error"));
            });
        });
    }

    public static void main(String[] args) {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "7070"));
        create("jdbc:h2:mem:books;DB_CLOSE_DELAY=-1").start(port);
    }
}
