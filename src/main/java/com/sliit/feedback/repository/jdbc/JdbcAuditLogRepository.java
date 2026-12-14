package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.report.AuditLogEntry;
import com.sliit.feedback.repository.AuditLogRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

/** JDBC storage for fixed-code staff audit events. */
@Repository
public class JdbcAuditLogRepository implements AuditLogRepository {
    private final JdbcTemplate jdbc;

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcAuditLogRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public AuditLogEntry save(AuditLogEntry entry) {
        if (entry.getId() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO audit_log(actor_user_id,occurred_at,action_code) VALUES (?,?,?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setLong(1, entry.getActorUserId());
                statement.setTimestamp(2, Timestamp.valueOf(entry.getOccurredAt()));
                statement.setString(3, entry.getAction());
                return statement;
            }, keys);
            entry.setId(keys.getKey().longValue());
        } else {
            jdbc.update("UPDATE audit_log SET actor_user_id=?,occurred_at=?,action_code=? WHERE audit_id=?",
                    entry.getActorUserId(), Timestamp.valueOf(entry.getOccurredAt()), entry.getAction(), entry.getId());
        }
        return entry;
    }

    @Override
    public AuditLogEntry findById(Long id) {
        List<AuditLogEntry> rows = jdbc.query("SELECT * FROM audit_log WHERE audit_id=?", this::mapEntry, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<AuditLogEntry> findAll() {
        return jdbc.query("SELECT * FROM audit_log ORDER BY occurred_at DESC", this::mapEntry);
    }

    @Override
    public List<AuditLogEntry> findByActorUserId(long actorUserId) {
        return jdbc.query("SELECT * FROM audit_log WHERE actor_user_id=? ORDER BY occurred_at DESC",
                this::mapEntry, actorUserId);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM audit_log WHERE audit_id=?", id) > 0;
    }

    private AuditLogEntry mapEntry(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
        return new AuditLogEntry(rs.getLong("audit_id"), rs.getLong("actor_user_id"),
                rs.getTimestamp("occurred_at").toLocalDateTime(), rs.getString("action_code"));
    }
}
