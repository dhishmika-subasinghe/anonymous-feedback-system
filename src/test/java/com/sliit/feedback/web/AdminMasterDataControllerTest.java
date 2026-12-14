package com.sliit.feedback.web;

import com.sliit.feedback.service.LecturerService;
import com.sliit.feedback.service.ModuleService;
import com.sliit.feedback.service.SemesterService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminMasterDataControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ModuleService modules;
    @Autowired private LecturerService lecturers;
    @Autowired private SemesterService semesters;

    @Test
    void administratorCanManageModuleLecturerAndSemesterRecords() throws Exception {
        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute("staffUserId", 1L);
        admin.setAttribute("staffRole", "ADMINISTRATOR");

        mockMvc.perform(post("/admin/modules").session(admin).param("code", "TEST-MODULE")
                        .param("name", "Synthetic test module"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/modules"));
        mockMvc.perform(post("/admin/lecturers").session(admin).param("name", "Synthetic Lecturer")
                        .param("email", "module-test@example.test"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/lecturers"));
        mockMvc.perform(post("/admin/semesters").session(admin).param("label", "Synthetic test semester"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/semesters"));

        assertTrue(modules.listAll().stream().anyMatch(module -> module.getCode().equals("TEST-MODULE")));
        assertTrue(lecturers.listAll().stream().anyMatch(lecturer -> lecturer.getEmail().equals("module-test@example.test")));
        assertTrue(semesters.listAll().stream().anyMatch(semester -> semester.getLabel().equals("Synthetic test semester")));
        mockMvc.perform(get("/admin/modules").session(admin))
                .andExpect(status().isOk()).andExpect(view().name("admin/modules/list"));
        mockMvc.perform(get("/admin/lecturers").session(admin))
                .andExpect(status().isOk()).andExpect(view().name("admin/lecturers/list"));
        mockMvc.perform(get("/admin/semesters").session(admin))
                .andExpect(status().isOk()).andExpect(view().name("admin/semesters/list"));
    }
}
