package com.example.books;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Repository layer: the only class that talks SQL. */
public class BookRepository {

    private final Database db;

    public BookRepository(Database db) {
        this.db = db;
    }

    public List<Book> findAll(String author) {
        String sql = author == null
                ? "SELECT id, title, author, published_year FROM books ORDER BY id"
                : "SELECT id, title, author, published_year FROM books WHERE LOWER(author) LIKE ? ORDER BY id";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (author != null) {
                ps.setString(1, "%" + author.toLowerCase() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> books = new ArrayList<>();
                while (rs.next()) {
                    books.add(map(rs));
                }
                return books;
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    public Optional<Book> findById(long id) {
        String sql = "SELECT id, title, author, published_year FROM books WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    public Book insert(BookRequest req) {
        String sql = "INSERT INTO books (title, author, published_year) VALUES (?, ?, ?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, req);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                long id = keys.getLong(1);
                return new Book(id, req.title(), req.author(), req.year());
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    /** Returns true if a row was updated, false if the id does not exist. */
    public boolean update(long id, BookRequest req) {
        String sql = "UPDATE books SET title = ?, author = ?, published_year = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, req);
            ps.setLong(4, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    public boolean delete(long id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM books WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    private static void bind(PreparedStatement ps, BookRequest req) throws SQLException {
        ps.setString(1, req.title());
        ps.setString(2, req.author());
        if (req.year() == null) {
            ps.setNull(3, Types.INTEGER);
        } else {
            ps.setInt(3, req.year());
        }
    }

    private static Book map(ResultSet rs) throws SQLException {
        int year = rs.getInt("published_year");
        return new Book(rs.getLong("id"), rs.getString("title"), rs.getString("author"),
                rs.wasNull() ? null : year);
    }
}
