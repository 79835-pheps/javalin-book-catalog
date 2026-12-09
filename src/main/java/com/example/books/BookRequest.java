package com.example.books;

/**
 * DTO for POST and PUT bodies. It has no id: the client never chooses the id,
 * the database does.
 */
public record BookRequest(String title, String author, Integer year) {
}
