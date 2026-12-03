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

    public AdminQuestionController(QuestionService service) {
        this.service = service;
    }

    // Show the list of all questions
    @GetMapping
    public String list(Model model) {
        model.addAttribute("questions", service.listAll());
        return LIST_PAGE;
    }

    // Show an empty form to add a question
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("editing", false);
        model.addAttribute("mandatory", true);
        return FORM_PAGE;
    }

    // The "Add" form was submitted
    @PostMapping
    public String create(@RequestParam String type,
                         @RequestParam String text,
                         @RequestParam(defaultValue = "false") boolean mandatory,
                         @RequestParam(required = false) String options,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            service.add(type, text, mandatory, options);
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
            return FORM_PAGE;
        }
    }

    // Show the form to edit one question
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model, RedirectAttributes redirect) {
        try {
            Question question = service.getById(id);
            model.addAttribute("editing", true);
            model.addAttribute("id", id);
            model.addAttribute("type", question.getType());
            model.addAttribute("text", question.getText());
            model.addAttribute("mandatory", question.isMandatory());
            return FORM_PAGE;
        } catch (QuestionNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/questions";
        }
    }

    // The "Edit" form was submitted
    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @RequestParam String text,
                         @RequestParam(defaultValue = "false") boolean mandatory,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            service.edit(id, text, mandatory);
            redirect.addFlashAttribute("message", "Question updated");
            return "redirect:/admin/questions";
        } catch (ValidationException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editing", true);
            model.addAttribute("id", id);
            model.addAttribute("type", service.getById(id).getType());
            model.addAttribute("text", text);
            model.addAttribute("mandatory", mandatory);
            return FORM_PAGE;
        } catch (QuestionNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/questions";
        }
    }

    // The "Deactivate" button was clicked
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
