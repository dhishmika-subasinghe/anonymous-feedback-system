package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.repository.SessionRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/** JDBC storage for sessions and their ordered question selections. */
@Repository
public class JdbcSessionRepository implements SessionRepository {
    private final JdbcTemplate jdbc;

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcSessionRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    @Transactional
    public FeedbackSession save(FeedbackSession session) {
        long moduleId = findOrCreate("SELECT module_id FROM modules WHERE module_code=?",
                "INSERT INTO modules(module_code,module_name) VALUES (?,?)", session.getModuleCode(),
                session.getModuleCode(), session.getModuleName());
        long lecturerId = findOrCreate("SELECT lecturer_id FROM lecturers WHERE email=?",
                "INSERT INTO lecturers(full_name,email) VALUES (?,?)", session.getLecturerEmail(),
                session.getLecturerName(), session.getLecturerEmail());
        long semesterId = findOrCreate("SELECT semester_id FROM semesters WHERE label=?",
                "INSERT INTO semesters(label) VALUES (?)", session.getSemester());
        if (session.getId() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO feedback_sessions(module_id,lecturer_id,semester_id,open_at,close_at,enrolment,min_responses,status) "
                                + "VALUES (?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
                statement.setLong(1, moduleId);
                statement.setLong(2, lecturerId);
                statement.setLong(3, semesterId);
                statement.setObject(4, session.getOpenAt());
                statement.setObject(5, session.getCloseAt());
                statement.setInt(6, session.getEnrolment());
                statement.setInt(7, session.getMinResponses());
                statement.setString(8, session.getStatus().name());
                return statement;
            }, keys);
            session.setId(keys.getKey().longValue());
        } else {
            jdbc.update("UPDATE feedback_sessions SET module_id=?,lecturer_id=?,semester_id=?,open_at=?,close_at=?,"
                            + "enrolment=?,min_responses=?,status=? WHERE session_id=?",
                    moduleId, lecturerId, semesterId, session.getOpenAt(), session.getCloseAt(),
                    session.getEnrolment(), session.getMinResponses(), session.getStatus().name(), session.getId());
        }
        jdbc.update("DELETE FROM session_questions WHERE session_id=?", session.getId());
        List<Long> questionIds = session.getQuestionIds();
        for (int index = 0; index < questionIds.size(); index++) {
            jdbc.update("INSERT INTO session_questions(session_id,question_id,question_position) VALUES (?,?,?)",
                    session.getId(), questionIds.get(index), index + 1);
        }
        return session;
    }

    private long findOrCreate(String selectSql, String insertSql, String key, String... insertValues) {
        List<Long> found = jdbc.query(selectSql, (rs, row) -> rs.getLong(1), key);
        if (!found.isEmpty()) return found.get(0);
        if (insertValues.length == 0) {
            jdbc.update(insertSql, key);
        } else if (insertValues.length == 1) {
            jdbc.update(insertSql, insertValues[0]);
        } else {
            jdbc.update(insertSql, (Object[]) insertValues);
        }
        return jdbc.queryForObject(selectSql, Long.class, key);
    }

    @Override
    public FeedbackSession findById(Long id) {
        List<FeedbackSession> rows = findSessions("WHERE fs.session_id=?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<FeedbackSession> findAll() {
        return findSessions("ORDER BY fs.session_id");
    }

    private List<FeedbackSession> findSessions(String suffix, Object... args) {
        return jdbc.query("SELECT fs.*,m.module_code,m.module_name,l.full_name,l.email,s.label "
                        + "FROM feedback_sessions fs JOIN modules m ON m.module_id=fs.module_id "
                        + "JOIN lecturers l ON l.lecturer_id=fs.lecturer_id "
                        + "JOIN semesters s ON s.semester_id=fs.semester_id " + suffix,
                (rs, row) -> {
                    long sessionId = rs.getLong("session_id");
                    List<Long> questionIds = jdbc.query("SELECT question_id FROM session_questions "
                                    + "WHERE session_id=? ORDER BY question_position",
                            (questionRs, questionRow) -> questionRs.getLong(1), sessionId);
                    return FeedbackSession.restore(sessionId, rs.getString("module_code"),
                            rs.getString("module_name"), rs.getString("full_name"), rs.getString("email"),
                            rs.getString("label"), rs.getTimestamp("open_at").toLocalDateTime(),
                            rs.getTimestamp("close_at").toLocalDateTime(), rs.getInt("enrolment"),
                            rs.getInt("min_responses"), SessionStatus.valueOf(rs.getString("status")), questionIds);
                }, args);
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM feedback_sessions WHERE session_id=?", id) > 0;
    }
}
