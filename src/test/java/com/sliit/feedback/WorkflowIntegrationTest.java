package com.sliit.feedback;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.response.Response;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.repository.QuestionRepository;
import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.repository.ResponseRepository;
import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.SessionScheduler;
import com.sliit.feedback.service.SessionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises schedule, anonymous submissions, automatic analysis, PDF storage, and review queue. */
@SpringBootTest(properties = "feedback.report-dir=target/test-reports")
@Transactional
class WorkflowIntegrationTest {
    private Path generatedReport;
    @Autowired private QuestionService questionService;
    @Autowired private SessionService sessionService;
    @Autowired private SessionScheduler scheduler;
    @Autowired private ResponseRepository responses;
    @Autowired private ReportRepository reports;

    @AfterEach
    void removeGeneratedFile() throws IOException {
        if (generatedReport != null) Files.deleteIfExists(generatedReport);
        Path testReports = Path.of("target/test-reports");
        if (Files.isDirectory(testReports)) {
            try (var paths = Files.list(testReports)) {
                if (paths.findAny().isEmpty()) Files.deleteIfExists(testReports);
            }
        }
    }

    @Test
    void closeEventBuildsAnonymousReportAndPlacesItInDeanQueue() {
        String token = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Question question = questionService.add("RATING", "Synthetic integration rating " + token, true, null, "LECTURER");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime closeAt = now.plusMinutes(5);
        FeedbackSession session = sessionService.create("E2E" + token, "Synthetic module", "Synthetic Lecturer",
                "lic-" + token.toLowerCase() + "@example.test", "Integration " + token,
                now.minusMinutes(1), closeAt, 20, 5, List.of(question.getId()));

        for (int index = 0; index < 6; index++) {
            responses.save(new Response(session.getId(), LocalDate.now(), List.of(new Answer(question.getId(), "5"))));
        }
        scheduler.updateStatuses(closeAt.plusSeconds(1));

        Report report = reports.findBySessionId(session.getId());
        assertEquals(SessionStatus.CLOSED, sessionService.getById(session.getId()).getStatus());
        assertTrue(report != null);
        assertEquals(ReportStatus.PENDING_APPROVAL, report.getStatus());
        generatedReport = Path.of(report.getFilePath());
        assertTrue(Files.isRegularFile(generatedReport));
    }
}
