package com.sliit.feedback.web;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.service.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin pages for managing questions (FR8).
 * Later this can be merged into the main AdminController.
 */
@Controller
@RequestMapping("/admin/questions")
public class AdminQuestionController {

    private static final String LIST_VIEW = "admin/questions/list";
    private static final String FORM_VIEW = "admin/questions/form";

    private final QuestionService service;

    public AdminQuestionController(QuestionService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("questions", service.listAll());
        return LIST_VIEW;
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("editing", false);
        model.addAttribute("mandatory", true);
        return FORM_VIEW;
    }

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
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editing", false);
            model.addAttribute("type", type);
            model.addAttribute("text", text);
            model.addAttribute("mandatory", mandatory);
            model.addAttribute("options", options);
            return FORM_VIEW;
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        Question question = service.getById(id);
        model.addAttribute("editing", true);
        model.addAttribute("id", id);
        model.addAttribute("type", question.getType());
        model.addAttribute("text", question.getText());
        model.addAttribute("mandatory", question.isMandatory());
        return FORM_VIEW;
    }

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
            return FORM_VIEW;
        }
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable long id, RedirectAttributes redirect) {
        service.deactivate(id);
        redirect.addFlashAttribute("message", "Question deactivated");
        return "redirect:/admin/questions";
    }

    @ExceptionHandler(QuestionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(QuestionNotFoundException e, Model model) {
        model.addAttribute("error", e.getMessage());
        model.addAttribute("questions", service.listAll());
        return LIST_VIEW;
    }
}
