package com.sliit.feedback.web;

import com.sliit.feedback.repository.ResponseRepository;
import com.sliit.feedback.service.AccessCodeService;
import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.SessionScheduler;
import com.sliit.feedback.service.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FeedbackFormControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private SessionService sessions;
    @Autowired private SessionScheduler scheduler;
    @Autowired private QuestionService questions;
    @Autowired private AccessCodeService accessCodes;
    @Autowired private ResponseRepository responses;

    @Test
    void validLinkLoadsResponsiveFormAndSubmitsAnAnonymousResponse() throws Exception {
        var question = questions.add("RATING", "Synthetic rating question", true, null);
        var session = sessions.create("STUDENT", "Synthetic student module", "Synthetic Lecturer",
                "student@example.test", "Synthetic semester", LocalDateTime.now().minusMinutes(1),
                LocalDateTime.now().plusHours(1), 25, 5, List.of(question.getId()));
        scheduler.updateStatuses(LocalDateTime.now());
        String code = accessCodes.generateBatch(session.getId(), 1).get(0);

        mockMvc.perform(get("/feedback/{id}", session.getId()).param("code", code))
                .andExpect(status().isOk()).andExpect(view().name("feedback/form"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"viewport\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Synthetic rating question")));

        mockMvc.perform(post("/feedback/{id}", session.getId()).param("code", code)
                        .param("answers[" + question.getId() + "]", "6"))
                .andExpect(status().isOk()).andExpect(view().name("feedback/form"));
        assertEquals(1, accessCodes.countUnused(session.getId()));

        mockMvc.perform(post("/feedback/{id}", session.getId()).param("code", code)
                        .param("answers[" + question.getId() + "]", "5"))
                .andExpect(status().isOk()).andExpect(view().name("feedback/confirmation"));
        assertEquals(1, responses.countBySessionId(session.getId()));
        assertEquals(0, accessCodes.countUnused(session.getId()));
    }

    @Test
    void missingOrUsedLinkDoesNotOpenTheForm() throws Exception {
        var question = questions.add("RATING", "Synthetic unavailable question", true, null);
        var session = sessions.create("OPEN", "Synthetic open module", "Synthetic Lecturer",
                "closed@example.test", "Synthetic semester", LocalDateTime.now().minusHours(2),
                LocalDateTime.now().plusHours(1), 25, 5, List.of(question.getId()));

        mockMvc.perform(get("/feedback/{id}", session.getId()).param("code", "unknown"))
                .andExpect(status().isOk()).andExpect(view().name("feedback/unavailable"));
    }
}
