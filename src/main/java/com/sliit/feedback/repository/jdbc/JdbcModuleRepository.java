package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.session.Module;
import com.sliit.feedback.repository.ModuleRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/** JDBC storage for modules. */
@Repository
public class JdbcModuleRepository implements ModuleRepository {
    private final JdbcTemplate jdbc;
    private final RowMapper<Module> mapper = (rs, row) -> new Module(
            rs.getLong("module_id"), rs.getString("module_code"), rs.getString("module_name"));

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcModuleRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public Module save(Module module) {
        if (module.getId() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO modules(module_code,module_name) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, module.getCode());
                statement.setString(2, module.getName());
                return statement;
            }, keys);
            module.setId(keys.getKey().longValue());
        } else {
            jdbc.update("UPDATE modules SET module_code=?, module_name=? WHERE module_id=?",
                    module.getCode(), module.getName(), module.getId());
        }
        return module;
    }

    @Override
    public Module findById(Long id) {
        List<Module> rows = jdbc.query("SELECT * FROM modules WHERE module_id=?", mapper, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Module> findAll() {
        return jdbc.query("SELECT * FROM modules ORDER BY module_code", mapper);
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM modules WHERE module_id=?", id) > 0;
    }
}
