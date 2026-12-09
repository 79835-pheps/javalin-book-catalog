package com.example.books;

import io.javalin.http.NotFoundResponse;

import java.util.List;

/**
 * Service layer: business rules. It knows nothing about HTTP requests or SQL.
 * Throwing NotFoundResponse makes Javalin answer 404 for us.
 */
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> list(String author) {
        return repository.findAll(author);
    }

    public Book get(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundResponse("Book " + id + " not found"));
    }

    public Book create(BookRequest req) {
        return repository.insert(clean(req));
    }

    public Book update(long id, BookRequest req) {
        BookRequest cleaned = clean(req);
        if (!repository.update(id, cleaned)) {
            throw new NotFoundResponse("Book " + id + " not found");
        }
        return new Book(id, cleaned.title(), cleaned.author(), cleaned.year());
    }

    public void delete(long id) {
        if (!repository.delete(id)) {
            throw new NotFoundResponse("Book " + id + " not found");
        }
    }

    /** Business rule: store titles and authors without extra spaces. */
    private static BookRequest clean(BookRequest req) {
        return new BookRequest(req.title().trim(), req.author().trim(), req.year());
    }
}
