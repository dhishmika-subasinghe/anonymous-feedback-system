package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.response.AccessCode;
import com.sliit.feedback.repository.AccessCodeRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/** Stores and consumes hashed codes without access to any response identifier. */
@Repository
public class JdbcAccessCodeRepository implements AccessCodeRepository {
    private final JdbcTemplate jdbc;

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcAccessCodeRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    @Transactional
    public void saveAll(List<AccessCode> accessCodes) {
        if (accessCodes == null || accessCodes.isEmpty()) return;
        jdbc.batchUpdate("INSERT INTO access_codes(code_hash,session_id,is_used,created_date) VALUES (?,?,?,?)",
                accessCodes, accessCodes.size(), (statement, code) -> {
                    statement.setString(1, code.getCodeHash());
                    statement.setLong(2, code.getSessionId());
                    statement.setBoolean(3, code.isUsed());
                    statement.setObject(4, code.getCreatedDate());
                });
    }

    @Override
    public AccessCode findByHash(String codeHash) {
        List<AccessCode> rows = jdbc.query("SELECT code_hash,session_id,is_used,created_date FROM access_codes WHERE code_hash=?",
                (rs, row) -> new AccessCode(rs.getString("code_hash"), rs.getLong("session_id"),
                        rs.getDate("created_date").toLocalDate(), rs.getBoolean("is_used")), codeHash);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public boolean consume(String codeHash, long sessionId) {
        return jdbc.update("UPDATE access_codes SET is_used=TRUE WHERE code_hash=? AND session_id=? AND is_used=FALSE",
                codeHash, sessionId) == 1;
    }

    @Override
    public List<AccessCode> findUnusedBySessionShuffled(long sessionId) {
        List<AccessCode> codes = jdbc.query("SELECT code_hash,session_id,is_used,created_date FROM access_codes "
                        + "WHERE session_id=? AND is_used=FALSE",
                (rs, row) -> new AccessCode(rs.getString("code_hash"), rs.getLong("session_id"),
                        rs.getDate("created_date").toLocalDate(), rs.getBoolean("is_used")), sessionId);
        Collections.shuffle(codes);
        return codes;
    }

    @Override
    public long countUnusedBySession(long sessionId) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM access_codes WHERE session_id=? AND is_used=FALSE",
                Long.class, sessionId);
        return count == null ? 0 : count;
    }
}
