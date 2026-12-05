package com.sliit.feedback.web;

import com.sliit.feedback.config.AppSettings;
import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The admin web pages for scheduling, viewing, editing and closing sessions. */
@Controller
@RequestMapping("/admin/sessions")
public class AdminSessionController {

    private static final String LIST_PAGE = "admin/sessions/list";
    private static final String FORM_PAGE = "admin/sessions/form";
    private static final String DETAILS_PAGE = "admin/sessions/details";
    private static final DateTimeFormatter DATE_TIME_INPUT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final SessionService sessionService;
    private final SessionScheduler scheduler;
    private final QuestionService questionService;
    private final AppSettings settings;

    /**
     * Creates the controller with the session, scheduler and question services.
     *
     * @param sessionService service that applies session rules
     * @param scheduler service that opens or closes sessions
     * @param questionService service that loads selected questions
     * @param settings application settings used by the form
     */
    public AdminSessionController(SessionService sessionService, SessionScheduler scheduler,
                                  QuestionService questionService, AppSettings settings) {
        this.sessionService = sessionService;
        this.scheduler = scheduler;
        this.questionService = questionService;
        this.settings = settings;
    }

    /**
     * Shows all feedback sessions.
     *
     * @param model values used by the page
     * @return the session-list page
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("sessions", sessionService.listAll());
        return LIST_PAGE;
    }

    /**
     * Shows the details of one session and its selected questions.
     *
     * @param id id of the session
     * @param model values used by the page
     * @param redirect error message used if the session is missing
     * @return the details page or a redirect to the session list
     */
    @GetMapping("/{id}")
    public String details(@PathVariable long id, Model model, RedirectAttributes redirect) {
        try {
            FeedbackSession session = sessionService.getById(id);
            model.addAttribute("feedbackSession", session);
            model.addAttribute("questions", getSelectedQuestions(session));
            return DETAILS_PAGE;
        } catch (SessionNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/sessions";
        }
    }

    /**
     * Shows an empty form for a new session.
     *
     * @param model values used by the page
     * @return the session form page
     */
    @GetMapping("/new")
    public String newForm(Model model) {
        Map<String, String> form = new HashMap<>();
        form.put("minResponses", String.valueOf(settings.getMinResponses()));
        showForm(model, form, new ArrayList<Long>(), null);
        model.addAttribute("editing", false);
        return FORM_PAGE;
    }

    /**
     * Shows a form filled with a scheduled session's current values.
     *
     * @param id id of the session
     * @param model values used by the page
     * @param redirect error message used when the session cannot be edited
     * @return the edit form or a redirect to the session list
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model, RedirectAttributes redirect) {
        try {
            FeedbackSession session = sessionService.getById(id);
            if (session.getStatus() != SessionStatus.SCHEDULED) {
                throw new SessionStateException("Only a scheduled session can be edited");
            }

            showForm(model, formValues(session), session.getQuestionIds(), null);
            model.addAttribute("editing", true);
            model.addAttribute("sessionId", id);
            return FORM_PAGE;
        } catch (SessionNotFoundException | SessionStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/sessions";
        }
    }

    /**
     * Creates a scheduled session from the submitted form.
     *
     * @param moduleCode module code
     * @param moduleName module name
     * @param lecturerName lecturer in charge
     * @param lecturerEmail lecturer email
     * @param semester semester label
     * @param openAt opening time from the form
     * @param closeAt closing time from the form
     * @param enrolment enrolment count from the form
     * @param minResponses minimum response count from the form
     * @param questionIds selected question ids
     * @param model values used when showing the form again
     * @param redirect success message used after saving
     * @return the form page or a redirect to the session list
     */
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
            Map<String, String> form = formValues(moduleCode, moduleName, lecturerName,
                    lecturerEmail, semester, openAt, closeAt, enrolment, minResponses);
            showForm(model, form, safeSelection(questionIds), e.getMessage());
            model.addAttribute("editing", false);
            return FORM_PAGE;
        }
    }

    /**
     * Saves changes to a scheduled session.
     *
     * @param id id of the session to update
     * @param moduleCode replacement module code
     * @param moduleName replacement module name
     * @param lecturerName replacement lecturer name
     * @param lecturerEmail replacement lecturer email
     * @param semester replacement semester label
     * @param openAt replacement opening time from the form
     * @param closeAt replacement closing time from the form
     * @param enrolment replacement enrolment count
     * @param minResponses replacement minimum response count
     * @param questionIds replacement question selection
     * @param model values used when showing the form again
     * @param redirect message used after saving or when the session cannot be edited
     * @return the form page or a redirect to the session details/list page
     */
    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @RequestParam String moduleCode,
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

            sessionService.edit(id, moduleCode, moduleName, lecturerName, lecturerEmail,
                    semester, open, close, enrolmentNumber, minNumber, questionIds);

            redirect.addFlashAttribute("message", "Session updated");
            return "redirect:/admin/sessions/" + id;

        } catch (ValidationException | QuestionNotFoundException e) {
            Map<String, String> form = formValues(moduleCode, moduleName, lecturerName,
                    lecturerEmail, semester, openAt, closeAt, enrolment, minResponses);
            showForm(model, form, safeSelection(questionIds), e.getMessage());
            model.addAttribute("editing", true);
            model.addAttribute("sessionId", id);
            return FORM_PAGE;
        } catch (SessionNotFoundException | SessionStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/sessions";
        }
    }

    /**
     * Closes an open session when the admin clicks the button.
     *
     * @param id id of the session to close
     * @param redirect success or error message for the session list
     * @return a redirect to the session list
     */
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

    private Map<String, String> formValues(FeedbackSession session) {
        return formValues(session.getModuleCode(), session.getModuleName(),
                session.getLecturerName(), session.getLecturerEmail(), session.getSemester(),
                session.getOpenAt().format(DATE_TIME_INPUT_FORMAT),
                session.getCloseAt().format(DATE_TIME_INPUT_FORMAT),
                String.valueOf(session.getEnrolment()),
                String.valueOf(session.getMinResponses()));
    }

    private Map<String, String> formValues(String moduleCode, String moduleName,
                                           String lecturerName, String lecturerEmail,
                                           String semester, String openAt, String closeAt,
                                           String enrolment, String minResponses) {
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
        return form;
    }

    private List<Long> safeSelection(List<Long> questionIds) {
        if (questionIds == null) {
            return new ArrayList<Long>();
        }
        return questionIds;
    }

    private List<Question> getSelectedQuestions(FeedbackSession session) {
        List<Question> questions = new ArrayList<>();
        for (Long questionId : session.getQuestionIds()) {
            questions.add(questionService.getById(questionId));
        }
        return questions;
    }

    private void showForm(Model model, Map<String, String> form,
                          List<Long> selectedIds, String error) {
        model.addAttribute("form", form);
        model.addAttribute("selectedIds", selectedIds);
        model.addAttribute("questions", questionService.listActive());
        model.addAttribute("error", error);
    }

    private LocalDateTime parseDateTime(String value, String fieldName) {
        try {
            return LocalDateTime.parse(value.trim());
        } catch (RuntimeException e) {
            throw new ValidationException(fieldName + " is not a valid date and time");
        }
    }

    private int parseNumber(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (RuntimeException e) {
            throw new ValidationException(fieldName + " must be a whole number");
        }
    }
}
