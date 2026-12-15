package com.sliit.feedback.web;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.service.QuestionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * The admin web pages for questions (FR8).
 * A controller receives the browser request, asks the service to do the work,
 * and then chooses which HTML page to show.
 */
@Controller
@RequestMapping("/admin/questions")
public class AdminQuestionController {

    private static final String LIST_PAGE = "admin/questions/list";
    private static final String FORM_PAGE = "admin/questions/form";

    private final QuestionService service;

    /**
     * Creates the controller with the service that manages questions.
     *
     * @param service service that applies question rules
     */
    public AdminQuestionController(QuestionService service) {
        this.service = service;
    }

    /**
     * Shows all saved questions.
     *
     * @param model values used by the page
     * @return the question-list page
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("questions", service.listAll());
        return LIST_PAGE;
    }

    /** Adds missing standard form questions to the question bank.
     * @param redirect message displayed after returning to the list
     * @return redirect to the question list
     */
    @PostMapping("/standard-form")
    public String loadStandardForm(RedirectAttributes redirect) {
        int added = service.loadStandardForm();
        redirect.addFlashAttribute("message", "Standard form loaded. Questions added: " + added);
        return "redirect:/admin/questions";
    }

    /**
     * Shows a blank form for a new question.
     *
     * @param model values used by the page
     * @return the question form page
     */
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("editing", false);
        model.addAttribute("mandatory", true);
        model.addAttribute("section", "GENERAL");
        return FORM_PAGE;
    }

    /**
     * Saves a question submitted by the admin, or shows the form with an error.
     *
     * @param type question type
     * @param text question text
     * @param mandatory whether an answer is required
     * @param options choices for a multiple-choice question
     * @param section label used to group the question in report scores
     * @param model values used when showing the form again
     * @param redirect messages used after a redirect
     * @return the form page or a redirect to the question list
     */
    @PostMapping
    public String create(@RequestParam String type,
                         @RequestParam String text,
                         @RequestParam(defaultValue = "false") boolean mandatory,
                         @RequestParam(required = false) String options,
                         @RequestParam(defaultValue = "GENERAL") String section,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            service.add(type, text, mandatory, options, section);
            redirect.addFlashAttribute("message", "Question added");
            return "redirect:/admin/questions";
        } catch (ValidationException e) {
            // something is wrong: show the form again with the error and the values the user typed
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editing", false);
            model.addAttribute("type", type);
            model.addAttribute("text", text);
            model.addAttribute("mandatory", mandatory);
            model.addAttribute("options", options);
            model.addAttribute("section", section);
            return FORM_PAGE;
        }
    }

    /**
     * Shows the current values of one question in the edit form.
     *
     * @param id id of the question
     * @param model values used by the page
     * @param redirect messages used after a redirect
     * @return the edit form or a redirect when the id is missing
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model, RedirectAttributes redirect) {
        try {
            Question question = service.getById(id);
            model.addAttribute("editing", true);
            model.addAttribute("id", id);
            model.addAttribute("type", question.getType());
            model.addAttribute("text", question.getText());
            model.addAttribute("mandatory", question.isMandatory());
            model.addAttribute("section", question.getSection());
            return FORM_PAGE;
        } catch (QuestionNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/questions";
        }
    }

    /**
     * Saves edited question text and its required/optional setting.
     *
     * @param id id of the question
     * @param text replacement question text
     * @param mandatory whether an answer is required
     * @param section replacement report section label
     * @param model values used when showing the form again
     * @param redirect messages used after a redirect
     * @return the form page or a redirect to the question list
     */
    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @RequestParam String text,
                         @RequestParam(defaultValue = "false") boolean mandatory,
                         @RequestParam(defaultValue = "GENERAL") String section,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            service.edit(id, text, mandatory, section);
            redirect.addFlashAttribute("message", "Question updated");
            return "redirect:/admin/questions";
        } catch (ValidationException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editing", true);
            model.addAttribute("id", id);
            model.addAttribute("type", service.getById(id).getType());
            model.addAttribute("text", text);
            model.addAttribute("mandatory", mandatory);
            model.addAttribute("section", section);
            return FORM_PAGE;
        } catch (QuestionNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/questions";
        }
    }

    /**
     * Hides a question from new sessions.
     *
     * @param id id of the question
     * @param redirect success or error message for the list page
     * @return a redirect to the question list
     */
    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable long id, RedirectAttributes redirect) {
        try {
            service.deactivate(id);
            redirect.addFlashAttribute("message", "Question deactivated");
        } catch (QuestionNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/questions";
    }
}
