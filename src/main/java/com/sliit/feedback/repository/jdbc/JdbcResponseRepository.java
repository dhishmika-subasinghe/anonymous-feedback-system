package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.response.Response;
import com.sliit.feedback.repository.ResponseRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Stores answers without recording a code hash, user id, network data, or exact time. */
@Repository
public class JdbcResponseRepository implements ResponseRepository {
    private final JdbcTemplate jdbc;

    /** Uses Spring's configured database connection pool. */
    /** Creates the repository with its JDBC helper.
     * @param jdbc helper for database queries
     */
    public JdbcResponseRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    @Transactional
    public void save(Response response) {
        UUID responseId = UUID.randomUUID();
        jdbc.update("INSERT INTO responses(response_id,session_id,submitted_date) VALUES (?,?,?)",
                responseId, response.getSessionId(), Date.valueOf(response.getSubmittedDate()));
        for (Answer answer : response.getAnswers()) {
            jdbc.update("INSERT INTO answers(response_id,question_id,answer_text) VALUES (?,?,?)",
                    responseId, Long.parseLong(answer.getQuestionId()), answer.getAnswerValue());
        }
    }

    @Override
    public List<Response> findBySessionShuffled(long sessionId) {
        List<Response> responses = jdbc.query("SELECT response_id,session_id,submitted_date FROM responses WHERE session_id=?",
                (rs, row) -> {
                    UUID responseId = rs.getObject("response_id", UUID.class);
                    List<Answer> answers = jdbc.query("SELECT question_id,answer_text FROM answers WHERE response_id=?",
                            (answerRs, answerRow) -> new Answer(Long.toString(answerRs.getLong("question_id")),
                                    answerRs.getString("answer_text")), responseId);
                    return new Response(rs.getLong("session_id"), rs.getDate("submitted_date").toLocalDate(), answers);
                }, sessionId);
        Collections.shuffle(responses);
        return new ArrayList<>(responses);
    }

    @Override
    public long countBySessionId(long sessionId) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM responses WHERE session_id=?", Long.class, sessionId);
        return count == null ? 0 : count;
    }
}
