package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.user.Administrator;
import com.sliit.feedback.domain.user.Dean;
import com.sliit.feedback.domain.user.LecturerInCharge;
import com.sliit.feedback.domain.user.User;
import com.sliit.feedback.domain.user.UserRole;
import com.sliit.feedback.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/** JDBC storage for staff accounts; only password hashes are stored. */
@Repository
public class JdbcUserRepository implements UserRepository {
    private final JdbcTemplate jdbc;

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcUserRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public User save(User user) {
        if (user.getId() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO users(full_name,email,password_hash,role) VALUES (?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, user.getName());
                statement.setString(2, user.getEmail());
                statement.setString(3, user.getPasswordHash());
                statement.setString(4, user.getRole().name());
                return statement;
            }, keys);
            user.setId(keys.getKey().longValue());
        } else {
            jdbc.update("UPDATE users SET full_name=?,email=?,password_hash=?,role=? WHERE user_id=?",
                    user.getName(), user.getEmail(), user.getPasswordHash(), user.getRole().name(), user.getId());
        }
        return user;
    }

    @Override
    public User findById(Long id) {
        List<User> rows = jdbc.query("SELECT * FROM users WHERE user_id=?", this::mapUser, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public User findByEmail(String email) {
        List<User> rows = jdbc.query("SELECT * FROM users WHERE LOWER(email)=LOWER(?)", this::mapUser, email);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<User> findAll() {
        return jdbc.query("SELECT * FROM users ORDER BY user_id", this::mapUser);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM users WHERE user_id=?", id) > 0;
    }

    private User mapUser(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
        long id = rs.getLong("user_id");
        String name = rs.getString("full_name");
        String email = rs.getString("email");
        String hash = rs.getString("password_hash");
        UserRole role = UserRole.valueOf(rs.getString("role"));
        return switch (role) {
            case ADMINISTRATOR -> new Administrator(id, name, email, hash);
            case DEAN -> new Dean(id, name, email, hash);
            case LECTURER_IN_CHARGE -> new LecturerInCharge(id, name, email, hash);
        };
    }
}
