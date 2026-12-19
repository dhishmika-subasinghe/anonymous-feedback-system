package com.sliit.feedback.web;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipInputStream;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.transaction.annotation.Transactional;

import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.SessionService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminAccessCodeControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private SessionService sessions;
    @Autowired private QuestionService questions;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void administratorCanDownloadCodesAndMatchingQrImagesWithoutStoringPlainCodes() throws Exception {
        var question = questions.add("RATING", "Synthetic rating", true, null);
        var session = sessions.create("ZIPTEST", "Synthetic module", "Synthetic lecturer",
                "zip@example.test", "Synthetic semester", LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2), 20, 5, List.of(question.getId()));
        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute("staffUserId", 1L);
        admin.setAttribute("staffRole", "ADMINISTRATOR");

                mockMvc.perform(get("/admin/sessions/{id}/codes", session.getId()).session(admin))
                .andExpect(status().isOk()).andExpect(view().name("admin/sessions/codes"))
                .andExpect(content().string(containsString(
                        "action=\"/admin/sessions/" + session.getId() + "/codes/preview\"")))
                .andExpect(content().string(containsString("ZIPTEST")));
        mockMvc.perform(post("/admin/sessions/{id}/codes/preview", session.getId())
                        .session(admin).param("count", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/sessions/codes"))
                .andExpect(content().string(containsString("QR codes generated")))
                .andExpect(content().string(containsString("data:image/png;base64,")))
                .andExpect(content().string(containsString("/admin/sessions/" + session.getId() + "/codes/download")));
        MvcResult result = mockMvc.perform(get("/admin/sessions/{id}/codes/download", session.getId())
                        .session(admin))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/zip"))
                .andReturn();

        List<String> entries = new ArrayList<>();
        String csv = "";
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(result.getResponse().getContentAsByteArray()))) {
            var entry = zip.getNextEntry();
            while (entry != null) {
                entries.add(entry.getName());
                byte[] content = zip.readAllBytes();
                if (entry.getName().equals("codes.csv")) csv = new String(content, StandardCharsets.UTF_8);
                entry = zip.getNextEntry();
            }
        }
        assertTrue(entries.contains("codes.csv"));
        assertTrue(entries.contains("qr/code-001.png"));
        assertTrue(entries.contains("qr/code-002.png"));
        String firstPlainCode = csv.split("\\r?\\n")[1].split(",")[1];
        List<String> hashes = jdbc.queryForList("SELECT code_hash FROM access_codes WHERE session_id=?",
                String.class, session.getId());
        assertFalse(hashes.contains(firstPlainCode));
        assertTrue(csv.contains("/feedback/" + session.getId() + "?code="));
    }
}
