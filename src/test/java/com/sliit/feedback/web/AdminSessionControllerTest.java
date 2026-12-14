package com.sliit.feedback.web;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.SessionService;
import com.sliit.feedback.service.ModuleService;
import com.sliit.feedback.service.LecturerService;
import com.sliit.feedback.service.SemesterService;
import com.sliit.feedback.repository.SessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminSessionControllerTest {

    private static final DateTimeFormatter FORM_DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired private ModuleService moduleService;
    @Autowired private LecturerService lecturerService;
    @Autowired private SemesterService semesterService;

    private MockHttpSession adminWebSession;

    private FeedbackSession session;
    private long questionId;

    @BeforeEach
    void setUp() {
        adminWebSession = new MockHttpSession();
        adminWebSession.setAttribute("staffUserId", 1L);
        adminWebSession.setAttribute("staffRole", "ADMINISTRATOR");
        Question question = questionService.add("RATING", "Test session question", true, null);
        questionId = question.getId();

        LocalDateTime open = LocalDateTime.now().plusDays(2).withSecond(0).withNano(0);
        LocalDateTime close = open.plusHours(6);
        session = sessionService.create("EC2943", "OOP session details test",
                "Dr. Silva", "silva@sliit.lk", "Y2S1 2026", open, close,
                60, 5, Arrays.asList(questionId));
    }

    @Test
    void detailsPageShowsSessionAndQuestion() throws Exception {
        mockMvc.perform(get("/admin/sessions/{id}", session.getId()).session(adminWebSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/sessions/details"))
                .andExpect(content().string(containsString("Session details")))
                .andExpect(content().string(containsString("OOP session details test")))
                .andExpect(content().string(containsString("Test session question")));
    }

    @Test
    void editPageShowsSavedSessionValues() throws Exception {
        mockMvc.perform(get("/admin/sessions/{id}/edit", session.getId()).session(adminWebSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/sessions/form"))
                .andExpect(content().string(containsString("Edit scheduled session")))
                .andExpect(content().string(containsString("OOP session details test")));
    }

    @Test
    void submittedEditUpdatesTheScheduledSession() throws Exception {
        moduleService.create("EDIT2500", "New OOP module name");
        lecturerService.create("Dr. Perera", "perera-edit@sliit.lk");
        semesterService.create("Y2S2-EDIT");
        LocalDateTime newOpen = LocalDateTime.now().plusDays(3).withSecond(0).withNano(0);
        LocalDateTime newClose = newOpen.plusHours(7);

        mockMvc.perform(post("/admin/sessions/{id}", session.getId()).session(adminWebSession)
                        .param("moduleCode", "EDIT2500")
                        .param("moduleName", "New OOP module name")
                        .param("lecturerName", "Dr. Perera")
                        .param("lecturerEmail", "perera-edit@sliit.lk")
                        .param("semester", "Y2S2-EDIT")
                        .param("openAt", newOpen.format(FORM_DATE_TIME_FORMAT))
                        .param("closeAt", newClose.format(FORM_DATE_TIME_FORMAT))
                        .param("enrolment", "70")
                        .param("minResponses", "8")
                        .param("questionIds", String.valueOf(questionId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/sessions/" + session.getId()));

        FeedbackSession updated = sessionService.getById(session.getId());
        assertEquals("EDIT2500", updated.getModuleCode());
        assertEquals("New OOP module name", updated.getModuleName());
        assertEquals("Dr. Perera", updated.getLecturerName());
        assertEquals(newOpen, updated.getOpenAt());
        assertEquals(70, updated.getEnrolment());
    }

    @Test
    void openSessionIsNotEditableFromWeb() throws Exception {
        session.open();
        sessionRepository.save(session);
        LocalDateTime open = LocalDateTime.now().plusDays(3).withSecond(0).withNano(0);

        mockMvc.perform(post("/admin/sessions/{id}", session.getId()).session(adminWebSession)
                        .param("moduleCode", "EC2493")
                        .param("moduleName", "Changed name")
                        .param("lecturerName", "Dr. Perera")
                        .param("lecturerEmail", "perera@sliit.lk")
                        .param("semester", "Y2S2 2026")
                        .param("openAt", open.format(FORM_DATE_TIME_FORMAT))
                        .param("closeAt", open.plusHours(7).format(FORM_DATE_TIME_FORMAT))
                        .param("enrolment", "70")
                        .param("minResponses", "8")
                        .param("questionIds", String.valueOf(questionId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/sessions"))
                .andExpect(flash().attributeExists("error"));

        assertEquals("OOP session details test", session.getModuleName());
    }
}
