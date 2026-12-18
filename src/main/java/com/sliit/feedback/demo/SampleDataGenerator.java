package com.sliit.feedback.demo;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.response.Response;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.repository.ResponseRepository;
import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.SessionScheduler;
import com.sliit.feedback.service.SessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Creates disposable, identity-free example feedback when demo mode is explicitly enabled. */
@Component
@ConditionalOnProperty(prefix = "feedback.demo", name = "seed", havingValue = "true")
public class SampleDataGenerator implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(SampleDataGenerator.class);
    private static final int SAMPLE_COUNT = 35;
    private final QuestionService questions;
    private final SessionService sessions;
    private final SessionScheduler scheduler;
    private final ResponseRepository responses;
    private final ReportRepository reports;

    /** Connects the demo generator to the same services used by the application.
     * @param questions service that creates sample questions
     * @param sessions service that creates the sample session
     * @param scheduler service that closes the sample session
     * @param responses repository that stores synthetic answers
     * @param reports repository used to read the generated report state
     */
    public SampleDataGenerator(QuestionService questions, SessionService sessions,
                               SessionScheduler scheduler, ResponseRepository responses,
                               ReportRepository reports) {
        this.questions = questions;
        this.sessions = sessions;
        this.scheduler = scheduler;
        this.responses = responses;
        this.reports = reports;
    }

    /** Seeds 35 synthetic anonymous submissions and immediately builds their pending report. */
    @Override
    public void run(ApplicationArguments args) {
        Question lecturerRating = questions.add("RATING", "The lectures explained concepts clearly", true,
                null, "LECTURER");
        Question moduleRating = questions.add("RATING", "The learning materials supported this module", true,
                null, "MODULE");
        Question comment = questions.add("TEXT", "What helped your learning?", false, null, "COMMENTS");

        LocalDateTime now = LocalDateTime.now();
        FeedbackSession session = sessions.create("EC2493", "Demo Object Oriented Programming",
                "Demo Lecturer", "demo.lic@example.test", "Demo Semester 2026",
                now.minusMinutes(2), now.plusHours(1), 40, 20,
                List.of(lecturerRating.getId(), moduleRating.getId(), comment.getId()));

        List<String> syntheticComments = List.of(
                "Worked examples made the topic easier to follow.",
                "The lecture notes helped me review the main ideas.",
                "Step-by-step explanations were useful.",
                "More practice questions would help with revision.",
                "The demonstrations connected ideas to practical work.",
                "Short topic summaries would help with revision.",
                "The worked problems showed how to apply the method.",
                "The lesson pace made it easier to take notes.",
                "More time for questions would be useful.");
        for (int index = 0; index < SAMPLE_COUNT; index++) {
            String commentText = index % 4 == 0 ? syntheticComments.get(index / 4) : "";
            List<Answer> answers = List.of(
                    new Answer(String.valueOf(lecturerRating.getId()), Integer.toString(3 + (index % 3))),
                    new Answer(String.valueOf(moduleRating.getId()), Integer.toString(3 + ((index + 1) % 3))),
                    new Answer(String.valueOf(comment.getId()), commentText));
            responses.save(new Response(session.getId(), LocalDate.now(), answers));
        }

        scheduler.updateStatuses(now);
        scheduler.closeManually(session.getId());
        Report report = reports.findBySessionId(session.getId());
        log.info("Created {} synthetic anonymous responses for demo session {}. Report status: {}; report file: {}",
                SAMPLE_COUNT, session.getModuleCode(), report == null ? "WITHHELD" : report.getStatus(),
                report == null ? "none" : report.getFilePath());
    }
}
