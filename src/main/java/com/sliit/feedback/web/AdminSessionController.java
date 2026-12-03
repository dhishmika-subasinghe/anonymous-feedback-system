package com.sliit.feedback.web;

import com.sliit.feedback.config.AppSettings;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.exception.SessionNotFoundException;
import com.sliit.feedback.exception.SessionStateException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.SessionScheduler;
import com.sliit.feedback.service.SessionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The admin web pages for feedback sessions: list, schedule a new one, close now (FR7, FR9). */
@Controller
@RequestMapping("/admin/sessions")
public class AdminSessionController {

    private static final String LIST_PAGE = "admin/sessions/list";
    private static final String FORM_PAGE = "admin/sessions/form";

    private final SessionService sessionService;
    private final SessionScheduler scheduler;
    private final QuestionService questionService;
    private final AppSettings settings;

    public AdminSessionController(SessionService sessionService, SessionScheduler scheduler,
                                  QuestionService questionService, AppSettings settings) {
        this.sessionService = sessionService;
        this.scheduler = scheduler;
        this.questionService = questionService;
        this.settings = settings;
    }

    // Show all sessions
    @GetMapping
    public String list(Model model) {
        model.addAttribute("sessions", sessionService.listAll());
        return LIST_PAGE;
    }

    // Show an empty form
    @GetMapping("/new")
    public String newForm(Model model) {
        Map<String, String> form = new HashMap<>();
        form.put("minResponses", String.valueOf(settings.getMinResponses()));   // default from the settings file
        showForm(model, form, new ArrayList<Long>(), null);
        return FORM_PAGE;
    }

    // The form was submitted
    @PostMapping
    public String create(@RequestParam String moduleCode,
                         @RequestParam String moduleName,
                         @RequestParam String lecturerName,
                         @RequestParam String lecturerEmail,
                         @RequestParam String semester,
                         @RequestParam String openAt,
                         @RequestParam String closeAt,
                         @RequestParam String enrolment,
                         @RequestParam String minResponses,
                         @RequestParam(required = false) List<Long> questionIds,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            LocalDateTime open = parseDateTime(openAt, "Open time");
            LocalDateTime close = parseDateTime(closeAt, "Close time");
            int enrolmentNumber = parseNumber(enrolment, "Enrolment");
            int minNumber = parseNumber(minResponses, "Minimum responses");

            sessionService.create(moduleCode, moduleName, lecturerName, lecturerEmail, semester,
                    open, close, enrolmentNumber, minNumber, questionIds);

            redirect.addFlashAttribute("message", "Session scheduled");
            return "redirect:/admin/sessions";

        } catch (ValidationException | QuestionNotFoundException e) {
            // show the form again with the error and the values the user typed
            Map<String, String> form = new HashMap<>();
            form.put("moduleCode", moduleCode);
            form.put("moduleName", moduleName);
            form.put("lecturerName", lecturerName);
            form.put("lecturerEmail", lecturerEmail);
            form.put("semester", semester);
            form.put("openAt", openAt);
            form.put("closeAt", closeAt);
            form.put("enrolment", enrolment);
            form.put("minResponses", minResponses);

            List<Long> selected = questionIds;
            if (selected == null) {
                selected = new ArrayList<Long>();
            }
            showForm(model, form, selected, e.getMessage());
            return FORM_PAGE;
        }
    }

    // The "Close now" button was clicked
    @PostMapping("/{id}/close")
    public String close(@PathVariable long id, RedirectAttributes redirect) {
        try {
            scheduler.closeManually(id);
            redirect.addFlashAttribute("message", "Session closed");
        } catch (SessionStateException | SessionNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/sessions";
    }

    // puts everything the form page needs into the model
    private void showForm(Model model, Map<String, String> form, List<Long> selectedIds, String error) {
        model.addAttribute("form", form);
        model.addAttribute("selectedIds", selectedIds);
        model.addAttribute("questions", questionService.listActive());
        model.addAttribute("error", error);
    }

    // "2026-12-06T09:00" (from the browser) -> LocalDateTime
    private LocalDateTime parseDateTime(String value, String fieldName) {
        try {
            return LocalDateTime.parse(value.trim());
        } catch (RuntimeException e) {
            throw new ValidationException(fieldName + " is not a valid date and time");
        }
    }

    // "60" -> 60
    private int parseNumber(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (RuntimeException e) {
            throw new ValidationException(fieldName + " must be a whole number");
        }
    }
}
