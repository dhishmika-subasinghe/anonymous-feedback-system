package com.sliit.feedback.config;

import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Spring-managed singleton wrapper around the configured connection pool.
 *
 * <p>Spring creates one instance of this component by default. The pool creates
 * each short-lived connection, so the application does not keep one connection
 * open forever.</p>
 */
@Component
public class DatabaseConnection {

    private final DataSource dataSource;

    /**
     * Uses the data source configured in application properties.
     *
     * @param dataSource configured JDBC connection pool
     */
    public DatabaseConnection(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Borrows a connection from the configured pool.
     *
     * @return a connection that the caller must close after use
     * @throws SQLException when the database cannot provide a connection
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
