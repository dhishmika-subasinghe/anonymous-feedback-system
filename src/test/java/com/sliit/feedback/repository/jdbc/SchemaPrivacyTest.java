package com.sliit.feedback.repository.jdbc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HashSet;
import java.util.Set;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SchemaPrivacyTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void responseTableHasOnlySessionAndDateMetadataForAnonymity() {
        Set<String> columns = columnsFor("RESPONSES");

        assertTrue(columns.contains("RESPONSE_ID"));
        assertTrue(columns.contains("SESSION_ID"));
        assertTrue(columns.contains("SUBMITTED_DATE"));
        assertFalse(columns.contains("STUDENT_ID"));
        assertFalse(columns.contains("ACCESS_CODE_ID"));
        assertFalse(columns.contains("CODE_HASH"));
        assertFalse(columns.contains("IP_ADDRESS"));
        assertFalse(columns.contains("USER_AGENT"));
        assertFalse(columns.contains("SUBMITTED_AT"));
    }

    @Test
    void codeAndResponseTablesDoNotContainCrossLinksAndResponseDateIsDateOnly() {
        Set<String> codeColumns = columnsFor("ACCESS_CODES");
        Set<String> responseColumns = columnsFor("RESPONSES");
        String dateType = jdbcTemplate.queryForObject(
                "SELECT DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS "
                        + "WHERE TABLE_NAME = 'RESPONSES' AND COLUMN_NAME = 'SUBMITTED_DATE'",
                String.class);

        assertTrue(codeColumns.contains("CODE_HASH"));
        assertFalse(codeColumns.contains("RESPONSE_ID"));
        assertFalse(responseColumns.contains("CODE_HASH"));
        assertFalse(responseColumns.contains("ACCESS_CODE_ID"));
        assertEquals("DATE", dateType);
    }

    @Test
    void responseForeignKeysNeverPointToAccessCodes() throws SQLException {
        try (Connection connection = jdbcTemplate.getDataSource().getConnection();
             ResultSet keys = connection.getMetaData().getImportedKeys(null, null, "RESPONSES")) {
            while (keys.next()) {
                assertFalse("ACCESS_CODES".equalsIgnoreCase(keys.getString("PKTABLE_NAME")));
            }
        }
    }

    private Set<String> columnsFor(String tableName) {
        return new HashSet<>(jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = ?",
                String.class,
                tableName));
    }
}
