package com.sliit.feedback.demo;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.domain.question.TextQuestion;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.repository.ResponseRepository;
import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.SessionScheduler;
import com.sliit.feedback.service.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SampleDataGeneratorTest {
    @Test
    void createsThirtyFiveIdentityFreeAnswersAndBuildsReport() throws Exception {
        QuestionService questions = mock(QuestionService.class);
        Question lecturer = question(1, new RatingQuestion("Lectures were clear", true));
        Question module = question(2, new RatingQuestion("Materials were useful", true));
        Question comment = question(3, new TextQuestion("What helped?", false));
        when(questions.add("RATING", "The lectures explained concepts clearly", true, null, "LECTURER"))
                .thenReturn(lecturer);
        when(questions.add("RATING", "The learning materials supported this module", true, null, "MODULE"))
                .thenReturn(module);
        when(questions.add("TEXT", "What helped your learning?", false, null, "COMMENTS"))
                .thenReturn(comment);

        SessionService sessions = mock(SessionService.class);
        FeedbackSession session = FeedbackSession.restore(42, "DEMO1234", "Demo module", "Demo lecturer",
                "demo.lic@example.test", "Demo Semester", LocalDateTime.now().minusMinutes(2),
                LocalDateTime.now().plusHours(1), 40, 20, com.sliit.feedback.domain.session.SessionStatus.SCHEDULED,
                List.of(1L, 2L, 3L));
        when(sessions.create(any(), any(), any(), any(), any(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(session);

        ResponseRepository responses = mock(ResponseRepository.class);
        SessionScheduler scheduler = mock(SessionScheduler.class);
        ReportRepository reports = mock(ReportRepository.class);
        when(reports.findBySessionId(42)).thenReturn(mock(Report.class));

        new SampleDataGenerator(questions, sessions, scheduler, responses, reports).run(mock(ApplicationArguments.class));

        verify(responses, times(35)).save(argThat(response -> response.getSessionId() == 42
                && response.getAnswers().size() == 3 && response.getSubmittedDate() != null));
        verify(scheduler).updateStatuses(any(LocalDateTime.class));
        verify(scheduler).closeManually(42);
        verify(reports).findBySessionId(42);
    }

    private Question question(long id, Question question) {
        question.setId(id);
        return question;
    }
}
