package com.sliit.feedback.repository.jdbc;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.MultipleChoiceQuestion;
import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.domain.report.AuditLogEntry;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.Lecturer;
import com.sliit.feedback.domain.session.Module;
import com.sliit.feedback.domain.session.Semester;
import com.sliit.feedback.domain.user.Administrator;
import com.sliit.feedback.repository.AuditLogRepository;
import com.sliit.feedback.repository.LecturerRepository;
import com.sliit.feedback.repository.ModuleRepository;
import com.sliit.feedback.repository.QuestionRepository;
import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.repository.SemesterRepository;
import com.sliit.feedback.repository.SessionRepository;
import com.sliit.feedback.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class JdbcRepositoryIntegrationTest {

    @Autowired private ModuleRepository modules;
    @Autowired private LecturerRepository lecturers;
    @Autowired private SemesterRepository semesters;
    @Autowired private QuestionRepository questions;
    @Autowired private SessionRepository sessions;
    @Autowired private UserRepository users;
    @Autowired private ReportRepository reports;
    @Autowired private AuditLogRepository auditLogs;

    @Test
    void savesAndLoadsAcademicAndWorkflowRecords() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Module module = modules.save(new Module(0, "T" + suffix, "Synthetic module"));
        Lecturer lecturer = lecturers.save(new Lecturer(0, "Synthetic Lecturer", suffix + "@example.test"));
        Semester semester = semesters.save(new Semester(0, "Synthetic " + suffix));
        Question question = new RatingQuestion("Synthetic rating question", true);
        question.setSection("MODULE");
        question = questions.save(question);
        MultipleChoiceQuestion choiceQuestion = (MultipleChoiceQuestion) questions.save(
                new MultipleChoiceQuestion("Synthetic choice question", false, List.of("Option A", "Option B")));
        FeedbackSession session = new FeedbackSession(module, lecturer, semester,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), 20, 5);
        session.assignQuestions(List.of(question.getId(), choiceQuestion.getId()));
        sessions.save(session);

        assertEquals(module.getName(), modules.findById(module.getId()).getName());
        assertEquals(lecturer.getEmail(), lecturers.findById(lecturer.getId()).getEmail());
        assertEquals(semester.getLabel(), semesters.findById(semester.getId()).getLabel());
        assertEquals(question.getText(), questions.findById(question.getId()).getText());
        assertEquals("MODULE", questions.findById(question.getId()).getSection());
        assertEquals(choiceQuestion.getOptions(),
                ((MultipleChoiceQuestion) questions.findById(choiceQuestion.getId())).getOptions());
        assertEquals(List.of(question.getId(), choiceQuestion.getId()), sessions.findById(session.getId()).getQuestionIds());
        session.open();
        sessions.save(session);
        assertEquals(com.sliit.feedback.domain.session.SessionStatus.OPEN,
                sessions.findById(session.getId()).getStatus());

        Administrator administrator = (Administrator) users.save(new Administrator(
                0, "Synthetic Admin", "admin-" + suffix + "@example.test", "test-hash-only"));
        Report report = reports.save(new Report(0, session.getId(), LocalDateTime.now()));
        AuditLogEntry audit = auditLogs.save(new AuditLogEntry(0, administrator.getId(),
                LocalDateTime.now(), "TEST_EVENT"));

        assertNotNull(users.findByEmail(administrator.getEmail()));
        assertEquals(report.getId(), reports.findBySessionId(session.getId()).getId());
        assertEquals("TEST_EVENT", auditLogs.findByActorUserId(administrator.getId()).get(0).getAction());
    }
}
