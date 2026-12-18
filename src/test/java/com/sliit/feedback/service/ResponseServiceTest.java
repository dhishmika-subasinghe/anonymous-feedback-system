package com.sliit.feedback.service;

import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.repository.ResponseRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResponseServiceTest {

    @Test
    void validatesThenConsumesCodeAndStoresOnlyAnonymousAnswers() {
        SessionService sessions = mock(SessionService.class);
        ResponseValidator validator = mock(ResponseValidator.class);
        AccessCodeService accessCodes = mock(AccessCodeService.class);
        ResponseRepository responses = mock(ResponseRepository.class);
        FeedbackSession session = new FeedbackSession("FLOW", "Flow module", "Synthetic Lecturer",
                "flow@example.test", "Flow semester", LocalDateTime.now().minusMinutes(1),
                LocalDateTime.now().plusMinutes(5), 30, 5);
        when(sessions.getById(9)).thenReturn(session);
        when(validator.validate(session, Map.of(1L, "5"))).thenReturn(List.of(new Answer("1", "5")));
        ResponseService service = new ResponseService(sessions, validator, accessCodes, responses);

        service.submit(9, "synthetic-code", Map.of(1L, "5"));

        verify(validator).validate(session, Map.of(1L, "5"));
        org.mockito.InOrder order = org.mockito.Mockito.inOrder(accessCodes, responses);
        order.verify(accessCodes).verifyAndConsume("synthetic-code", 9);
        order.verify(responses).save(org.mockito.ArgumentMatchers.argThat(response ->
                response.getSessionId() == 9 && response.getSubmittedDate() != null
                        && response.getAnswers().get(0).getAnswerValue().equals("5")));
    }
}
