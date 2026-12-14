package com.sliit.feedback.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Checks that Spring's schema.sql created the required tables before the app serves requests. */
@Component
public class SchemaInitializer implements ApplicationRunner {

    private static final String REQUIRED_TABLE = "FEEDBACK_SESSIONS";

    private final DatabaseConnection databaseConnection;

    /** Creates the startup check with the configured connection provider.
     * @param databaseConnection provider for the configured database connection
     */
    public SchemaInitializer(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    /**
     * Verifies that the schema initializer created the session table.
     *
     * @param args application command-line arguments
     */
    @Override
    public void run(ApplicationArguments args) {
        try (Connection connection = databaseConnection.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            try (ResultSet tables = metadata.getTables(null, null, REQUIRED_TABLE, new String[]{"TABLE"})) {
                if (!tables.next()) {
                    throw new IllegalStateException(
                            "Database schema is missing required table: " + REQUIRED_TABLE);
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not verify the database schema", exception);
        }
    }
}
