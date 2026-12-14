package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.question.MultipleChoiceQuestion;
import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.QuestionFactory;
import com.sliit.feedback.repository.QuestionRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/** JDBC storage for questions, including their ordered multiple-choice options. */
@Repository
public class JdbcQuestionRepository implements QuestionRepository {
    private final JdbcTemplate jdbc;

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcQuestionRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    @Transactional
    public Question save(Question question) {
        if (question.getId() == 0) {
            KeyHolder keys = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO questions(question_type,question_text,is_mandatory,is_active,section_code) VALUES (?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, question.getType());
                statement.setString(2, question.getText());
                statement.setBoolean(3, question.isMandatory());
                statement.setBoolean(4, question.isActive());
                statement.setString(5, question.getSection());
                return statement;
            }, keys);
            question.setId(keys.getKey().longValue());
        } else {
            jdbc.update("UPDATE questions SET question_type=?,question_text=?,is_mandatory=?,is_active=?,section_code=? WHERE question_id=?",
                    question.getType(), question.getText(), question.isMandatory(), question.isActive(),
                    question.getSection(), question.getId());
        }
        jdbc.update("DELETE FROM question_options WHERE question_id=?", question.getId());
        if (question instanceof MultipleChoiceQuestion multipleChoice) {
            for (int index = 0; index < multipleChoice.getOptions().size(); index++) {
                jdbc.update("INSERT INTO question_options(question_id,option_position,option_text) VALUES (?,?,?)",
                        question.getId(), index + 1, multipleChoice.getOptions().get(index));
            }
        }
        return question;
    }

    @Override
    public Question findById(Long id) {
        List<Question> rows = jdbc.query("SELECT * FROM questions WHERE question_id=?", (rs, row) -> {
            String type = rs.getString("question_type");
            String text = rs.getString("question_text");
            boolean mandatory = rs.getBoolean("is_mandatory");
            Question question;
            if ("MULTIPLE_CHOICE".equals(type)) {
                List<String> options = jdbc.query("SELECT option_text FROM question_options WHERE question_id=? ORDER BY option_position",
                        (optionRs, optionRow) -> optionRs.getString(1), rs.getLong("question_id"));
                question = new MultipleChoiceQuestion(text, mandatory, options);
            } else {
                question = QuestionFactory.create(type, text, mandatory, null);
            }
            question.setSection(rs.getString("section_code"));
            question.setId(rs.getLong("question_id"));
            if (!rs.getBoolean("is_active")) question.deactivate();
            return question;
        }, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Question> findAll() {
        List<Long> ids = jdbc.query("SELECT question_id FROM questions ORDER BY question_id",
                (rs, row) -> rs.getLong(1));
        return ids.stream().map(this::findById).toList();
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM questions WHERE question_id=?", id) > 0;
    }
}
