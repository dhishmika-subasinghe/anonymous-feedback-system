package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.domain.response.AccessCode;
import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.response.Response;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.repository.AccessCodeRepository;
import com.sliit.feedback.repository.QuestionRepository;
import com.sliit.feedback.repository.ResponseRepository;
import com.sliit.feedback.repository.SessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class AnonymousRepositoryTest {

    @Autowired private AccessCodeRepository accessCodes;
    @Autowired private ResponseRepository responses;
    @Autowired private QuestionRepository questions;
    @Autowired private SessionRepository sessions;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void consumesCodesOnceAndStoresResponsesWithoutCodeLinks() {
        var question = questions.save(new RatingQuestion("Synthetic rating", true));
        FeedbackSession session = new FeedbackSession("ANON", "Synthetic module", "Synthetic lecturer",
                "anon@example.test", "Synthetic semester", LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2), 30, 5);
        session.assignQuestions(List.of(question.getId()));
        sessions.save(session);

        String hash1 = "a".repeat(64);
        String hash2 = "b".repeat(64);
        accessCodes.saveAll(List.of(
                new AccessCode(hash1, session.getId(), LocalDate.now(), false),
                new AccessCode(hash2, session.getId(), LocalDate.now(), false)));
        assertEquals(2, accessCodes.countUnusedBySession(session.getId()));
        assertTrue(accessCodes.consume(hash1, session.getId()));
        assertFalse(accessCodes.consume(hash1, session.getId()));

        responses.save(new Response(session.getId(), LocalDate.now(), List.of(new Answer(String.valueOf(question.getId()), "5"))));
        responses.save(new Response(session.getId(), LocalDate.now(), List.of(new Answer(String.valueOf(question.getId()), "4"))));

        assertEquals(1, accessCodes.countUnusedBySession(session.getId()));
        assertEquals(2, responses.countBySessionId(session.getId()));
        assertEquals(2, responses.findBySessionShuffled(session.getId()).size());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_NAME='RESPONSES' AND COLUMN_NAME IN ('CODE_HASH','ACCESS_CODE_ID','STUDENT_ID','IP_ADDRESS')",
                Integer.class));
    }
}
