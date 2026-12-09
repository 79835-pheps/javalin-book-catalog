package com.example.books;

/** Our own exception type, so App can map database failures to one clean JSON response. */
public class DatabaseException extends RuntimeException {
    public DatabaseException(Throwable cause) {
        super(cause);
    }
}
