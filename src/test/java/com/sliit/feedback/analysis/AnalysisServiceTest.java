package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.response.Response;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.repository.QuestionRepository;
import com.sliit.feedback.repository.ResponseRepository;
import com.sliit.feedback.service.ReportPreparationService;
import com.sliit.feedback.service.SessionScheduler;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnalysisServiceTest {
    @Test
    void registersForCloseEventsAndBuildsAnonymousQuestionAndSessionSummaries() {
        SessionScheduler scheduler = mock(SessionScheduler.class);
        ResponseRepository responseRepository = mock(ResponseRepository.class);
        QuestionRepository questionRepository = mock(QuestionRepository.class);
        AnalysisService service = new AnalysisService(scheduler, responseRepository, questionRepository,
                List.of(new RatingAnalysis(new StatisticsCalculator()), new MultipleChoiceAnalysis(),
                        new TextAnalysis(new CommentAnalyzer("helpful,clear", "poor,confusing"))),
                new AnalysisSummaryCalculator(), new InsightAnalyzer(), new MinResponseChecker(1),
                mock(ReportPreparationService.class));
        verify(scheduler).addListener(service);

        RatingQuestion question = new RatingQuestion("Rate the module", true);
        question.setId(7);
        question.setSection("MODULE");
        when(questionRepository.findById(7L)).thenReturn(question);
        Response response = new Response(3, LocalDate.now(), List.of(new Answer("7", "5"), new Answer("8", "unused")));
        when(responseRepository.countBySessionId(3)).thenReturn(1L);
        when(responseRepository.findBySessionShuffled(3)).thenReturn(List.of(response));

        FeedbackSession session = new FeedbackSession("EC2943", "OOP", "Lecturer", "lic@example.com",
                "S1", LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), 20, 3);
        session.setId(3);
        session.assignQuestions(List.of(7L));
        service.onSessionClosed(session);

        SessionAnalysis result = service.findCompleted(3);
        assertNotNull(result);
        assertEquals(1L, result.summary().responseCount());
        assertEquals(5.0, result.summary().sectionScores().get("MODULE"), 0.0001);
        assertEquals(1, result.questions().size());
        assertEquals(1L, result.questions().get(0).answerCount());
        assertEquals(List.of("MODULE (average 5.00/5)"), result.insights().strengths());
        assertFalse(result.reportReadiness().eligible());
        assertEquals(1, service.findWithheldReports().size());
    }
}
