package com.example.books;

import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * API tests: JavalinTest starts the real server on a random port,
 * sends real HTTP requests and stops it again.
 */
class BookApiTest {

    // Each test gets its own fresh in-memory database
    private Javalin newApp(String dbName) {
        return App.create("jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1");
    }

    @Test
    void listReturnsSampleBooks() {
        JavalinTest.test(newApp("list"), (server, client) -> {
            var response = client.get("/api/books");
            assertEquals(200, response.code());
            assertTrue(response.body().string().contains("Effective Java"));
        });
    }

    @Test
    void filterByAuthor() {
        JavalinTest.test(newApp("filter"), (server, client) -> {
            String body = client.get("/api/books?author=bloch").body().string();
            assertTrue(body.contains("Effective Java"));
            assertTrue(!body.contains("Clean Code"));
        });
    }

    @Test
    void createReturns201() {
        JavalinTest.test(newApp("create"), (server, client) -> {
            var response = client.post("/api/books",
                    "{\"title\":\"Refactoring\",\"author\":\"Martin Fowler\",\"year\":2018}");
            assertEquals(201, response.code());
            assertTrue(response.body().string().contains("\"id\":4"));
        });
    }

    @Test
    void invalidBodyReturns400() {
        JavalinTest.test(newApp("invalid"), (server, client) -> {
            var response = client.post("/api/books", "{\"title\":\"\",\"author\":\"X\"}");
            assertEquals(400, response.code());
            assertTrue(response.body().string().contains("title is required"));
        });
    }

    @Test
    void unknownIdReturns404() {
        JavalinTest.test(newApp("missing"), (server, client) -> {
            assertEquals(404, client.get("/api/books/999").code());
        });
    }

    @Test
    void nonNumericIdReturns400() {
        JavalinTest.test(newApp("badid"), (server, client) -> {
            assertEquals(400, client.get("/api/books/abc").code());
        });
    }

    @Test
    void deleteReturns204ThenBookIsGone() {
        JavalinTest.test(newApp("delete"), (server, client) -> {
            assertEquals(204, client.delete("/api/books/1").code());
            assertEquals(404, client.get("/api/books/1").code());
        });
    }
}
