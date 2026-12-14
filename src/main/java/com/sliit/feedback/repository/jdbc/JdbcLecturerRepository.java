package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.session.Lecturer;
import com.sliit.feedback.repository.LecturerRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/** JDBC storage for lecturer records. */
@Repository
public class JdbcLecturerRepository implements LecturerRepository {
    private final JdbcTemplate jdbc;
    private final RowMapper<Lecturer> mapper = (rs, row) -> new Lecturer(
            rs.getLong("lecturer_id"), rs.getString("full_name"), rs.getString("email"));

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcLecturerRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public Lecturer save(Lecturer lecturer) {
        if (lecturer.getId() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO lecturers(full_name,email) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, lecturer.getName());
                statement.setString(2, lecturer.getEmail());
                return statement;
            }, keys);
            lecturer.setId(keys.getKey().longValue());
        } else {
            jdbc.update("UPDATE lecturers SET full_name=?, email=? WHERE lecturer_id=?",
                    lecturer.getName(), lecturer.getEmail(), lecturer.getId());
        }
        return lecturer;
    }

    @Override
    public Lecturer findById(Long id) {
        List<Lecturer> rows = jdbc.query("SELECT * FROM lecturers WHERE lecturer_id=?", mapper, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Lecturer> findAll() {
        return jdbc.query("SELECT * FROM lecturers ORDER BY full_name", mapper);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM lecturers WHERE lecturer_id=?", id) > 0;
    }
}
