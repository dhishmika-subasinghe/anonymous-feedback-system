package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.session.Semester;
import com.sliit.feedback.repository.SemesterRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/** JDBC storage for semester labels. */
@Repository
public class JdbcSemesterRepository implements SemesterRepository {
    private final JdbcTemplate jdbc;
    private final RowMapper<Semester> mapper = (rs, row) -> new Semester(
            rs.getLong("semester_id"), rs.getString("label"));

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcSemesterRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public Semester save(Semester semester) {
        if (semester.getId() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO semesters(label) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, semester.getLabel());
                return statement;
            }, keys);
            semester.setId(keys.getKey().longValue());
        } else {
            jdbc.update("UPDATE semesters SET label=? WHERE semester_id=?", semester.getLabel(), semester.getId());
        }
        return semester;
    }

    @Override
    public Semester findById(Long id) {
        List<Semester> rows = jdbc.query("SELECT * FROM semesters WHERE semester_id=?", mapper, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Semester> findAll() {
        return jdbc.query("SELECT * FROM semesters ORDER BY label", mapper);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM semesters WHERE semester_id=?", id) > 0;
    }
}
