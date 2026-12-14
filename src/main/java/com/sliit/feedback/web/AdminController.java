package com.sliit.feedback.web;

import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.service.LecturerService;
import com.sliit.feedback.service.ModuleService;
import com.sliit.feedback.service.SemesterService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin pages for modules, lecturer contacts, and semester labels. */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private final ModuleService modules;
    private final LecturerService lecturers;
    private final SemesterService semesters;

    /**
     * Creates the controller with the three academic-data services.
     * @param modules module record service
     * @param lecturers lecturer contact service
     * @param semesters semester label service
     */
    public AdminController(ModuleService modules, LecturerService lecturers, SemesterService semesters) {
        this.modules = modules;
        this.lecturers = lecturers;
        this.semesters = semesters;
    }

    /**
     * Shows all module records and their add/edit forms.
     * @param model view data
     * @return module list template
     */
    @GetMapping("/modules")
    public String modules(Model model) {
        model.addAttribute("modules", modules.listAll());
        return "admin/modules/list";
    }

    /**
     * Adds or updates a module.
     * @param id existing id for edits, or null for a new module
     * @param code module code
     * @param name module display name
     * @param redirect redirect attributes for the result message
     * @return module list route
     */
    @PostMapping("/modules")
    public String saveModule(@RequestParam(required = false) Long id, @RequestParam String code,
                             @RequestParam String name, RedirectAttributes redirect) {
        try {
            if (id == null) modules.create(code, name); else modules.update(id, code, name);
            redirect.addFlashAttribute("message", id == null ? "Module added" : "Module updated");
        } catch (ValidationException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/modules";
    }

    /**
     * Deletes an unused module.
     * @param id module id to remove
     * @param redirect redirect attributes for the result message
     * @return module list route
     */
    @PostMapping("/modules/delete")
    public String deleteModule(@RequestParam long id, RedirectAttributes redirect) {
        try { modules.delete(id); redirect.addFlashAttribute("message", "Module deleted"); }
        catch (ValidationException exception) { redirect.addFlashAttribute("error", exception.getMessage()); }
        return "redirect:/admin/modules";
    }

    /**
     * Shows all lecturer contact records.
     * @param model view data
     * @return lecturer list template
     */
    @GetMapping("/lecturers")
    public String lecturers(Model model) {
        model.addAttribute("lecturers", lecturers.listAll());
        return "admin/lecturers/list";
    }

    /**
     * Adds or updates a lecturer and the email used for an approved report.
     * @param id existing id for edits, or null for a new lecturer
     * @param name lecturer display name
     * @param email LIC email address
     * @param redirect redirect attributes for the result message
     * @return lecturer list route
     */
    @PostMapping("/lecturers")
    public String saveLecturer(@RequestParam(required = false) Long id, @RequestParam String name,
                               @RequestParam String email, RedirectAttributes redirect) {
        try {
            if (id == null) lecturers.create(name, email); else lecturers.update(id, name, email);
            redirect.addFlashAttribute("message", id == null ? "Lecturer added" : "Lecturer updated");
        } catch (ValidationException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/lecturers";
    }

    /**
     * Deletes a lecturer who is not linked to a feedback session.
     * @param id lecturer id to remove
     * @param redirect redirect attributes for the result message
     * @return lecturer list route
     */
    @PostMapping("/lecturers/delete")
    public String deleteLecturer(@RequestParam long id, RedirectAttributes redirect) {
        try { lecturers.delete(id); redirect.addFlashAttribute("message", "Lecturer deleted"); }
        catch (ValidationException exception) { redirect.addFlashAttribute("error", exception.getMessage()); }
        return "redirect:/admin/lecturers";
    }

    /**
     * Shows all academic semester labels.
     * @param model view data
     * @return semester list template
     */
    @GetMapping("/semesters")
    public String semesters(Model model) {
        model.addAttribute("semesters", semesters.listAll());
        return "admin/semesters/list";
    }

    /**
     * Adds or updates a semester label.
     * @param id existing id for edits, or null for a new semester
     * @param label semester label
     * @param redirect redirect attributes for the result message
     * @return semester list route
     */
    @PostMapping("/semesters")
    public String saveSemester(@RequestParam(required = false) Long id, @RequestParam String label,
                               RedirectAttributes redirect) {
        try {
            if (id == null) semesters.create(label); else semesters.update(id, label);
            redirect.addFlashAttribute("message", id == null ? "Semester added" : "Semester updated");
        } catch (ValidationException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/semesters";
    }

    /**
     * Deletes a semester that is not linked to a feedback session.
     * @param id semester id to remove
     * @param redirect redirect attributes for the result message
     * @return semester list route
     */
    @PostMapping("/semesters/delete")
    public String deleteSemester(@RequestParam long id, RedirectAttributes redirect) {
        try { semesters.delete(id); redirect.addFlashAttribute("message", "Semester deleted"); }
        catch (ValidationException exception) { redirect.addFlashAttribute("error", exception.getMessage()); }
        return "redirect:/admin/semesters";
    }
}
