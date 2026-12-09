package com.example.books;

import io.javalin.Javalin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;

/**
 * The "raw" version, for comparison in the presentation: SQL, validation and
 * HTTP are all mixed inside one handler. It works, but it is hard to test and
 * hard to change. App.java splits the same job into controller, service and
 * repository.
 *
 * Run it from your IDE (main method) and open http://localhost:7071/raw/books/1
 */
public class RawApp {

    public static void main(String[] args) {
        String url = "jdbc:h2:mem:raw;DB_CLOSE_DELAY=-1";
        new Database(url).init();

        Javalin.create(config -> {
            config.routes.get("/raw/books/{id}", ctx -> {
                long id = Long.parseLong(ctx.pathParam("id"));
                try (Connection c = DriverManager.getConnection(url, "sa", "");
                     PreparedStatement ps = c.prepareStatement(
                             "SELECT id, title, author, published_year FROM books WHERE id = ?")) {
                    ps.setLong(1, id);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        ctx.status(404).json(Map.of("error", "not found"));
                        return;
                    }
                    ctx.json(Map.of(
                            "id", rs.getLong("id"),
                            "title", rs.getString("title"),
                            "author", rs.getString("author"),
                            "year", rs.getInt("published_year")));
                }
            });
        }).start(7071);
    }
}
