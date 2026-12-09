package com.example.books;

/** A book as stored in the database and returned as JSON. */
public record Book(long id, String title, String author, Integer year) {
}
