package com.sliit.feedback.config;

import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DatabaseConnectionTest {

    @Test
    void borrowsConnectionsFromTheConfiguredDataSource() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        when(dataSource.getConnection()).thenReturn(connection);

        Connection result = new DatabaseConnection(dataSource).getConnection();

        assertSame(connection, result);
        verify(dataSource).getConnection();
    }
}
