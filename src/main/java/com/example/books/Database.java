package com.example.books;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Connection management, by hand. Javalin has no DataSource, no JPA and no
 * auto-configuration, so we open JDBC connections ourselves.
 * (In production you would use a pool such as HikariCP here.)
 */
public class Database {

    private final String jdbcUrl;

    public Database(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, "sa", "");
    }

    /** Creates the table and some sample data. Plain SQL, no ORM. */
    public void init() {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS books (
                        id     BIGINT AUTO_INCREMENT PRIMARY KEY,
                        title  VARCHAR(200) NOT NULL,
                        author VARCHAR(200) NOT NULL,
                        published_year INT
                    )""");
            st.execute("DELETE FROM books");
            st.execute("""
                    INSERT INTO books (title, author, published_year) VALUES
                      ('Clean Code', 'Robert C. Martin', 2008),
                      ('Effective Java', 'Joshua Bloch', 2018),
                      ('The Pragmatic Programmer', 'Andrew Hunt', 1999)""");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not initialise database", e);
        }
    }
}
