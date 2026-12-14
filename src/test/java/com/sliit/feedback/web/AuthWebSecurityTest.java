package com.sliit.feedback.web;

import com.sliit.feedback.domain.user.UserRole;
import com.sliit.feedback.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthWebSecurityTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private AuthService authService;

    @Test
    void administratorPagesRequireAdministratorRole() throws Exception {
        MockHttpSession deanSession = staffSession("DEAN");
        MockHttpSession adminSession = staffSession("ADMINISTRATOR");

        mockMvc.perform(get("/admin/questions"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/admin/questions").session(deanSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/questions").session(adminSession))
                .andExpect(status().isOk());
    }

    @Test
    void administratorAndDeanReportPagesRenderForTheirRoles() throws Exception {
        mockMvc.perform(get("/admin/reports").session(staffSession("ADMINISTRATOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reports/list"));
        mockMvc.perform(get("/dean/reports").session(staffSession("DEAN")))
                .andExpect(status().isOk())
                .andExpect(view().name("dean/reports/list"));
    }

    @Test
    void successfulLoginCreatesRoleSessionAndLogoutEndsIt() throws Exception {
        authService.createAccount(UserRole.ADMINISTRATOR, "Synthetic Admin",
                "auth-admin@example.test", "synthetic-test-password-1");

        var result = mockMvc.perform(post("/login")
                        .param("email", "auth-admin@example.test")
                        .param("password", "synthetic-test-password-1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/questions"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        org.junit.jupiter.api.Assertions.assertEquals("ADMINISTRATOR", session.getAttribute("staffRole"));
        mockMvc.perform(post("/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
    }

    @Test
    void failedLoginUsesGenericError() throws Exception {
        mockMvc.perform(post("/login").param("email", "missing@example.test")
                        .param("password", "synthetic-test-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("error", "Email or password is incorrect."));
    }

    private MockHttpSession staffSession(String role) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("staffUserId", 1L);
        session.setAttribute("staffRole", role);
        return session;
    }
}
