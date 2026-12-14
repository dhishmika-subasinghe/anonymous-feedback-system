package com.sliit.feedback.web;

import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.analysis.AnalysisService;
import com.sliit.feedback.service.ReportDeliveryService;
import com.sliit.feedback.exception.ValidationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Lets administrators see workflow state and Dean rejection notes. */
@Controller
@RequestMapping("/admin/reports")
public class AdminReportController {
    private final ReportRepository reports;
    private final ReportDeliveryService delivery;
    private final AnalysisService analysis;

    /** Creates the report status page with report, delivery, and analysis services. */
    public AdminReportController(ReportRepository reports, ReportDeliveryService delivery, AnalysisService analysis) {
        this.reports = reports;
        this.delivery = delivery;
        this.analysis = analysis;
    }

    /** Shows report approval/delivery states and current withheld-session alerts. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("reports", reports.findAll());
        model.addAttribute("withheldReports", analysis.findWithheldReports());
        return "admin/reports/list";
    }

    /** Makes an Administrator-requested send attempt for an approved report. */
    @PostMapping("/{id}/retry")
    public String retry(@PathVariable long id, RedirectAttributes redirect) {
        try {
            delivery.deliverApproved(id);
            redirect.addFlashAttribute("message", "Delivery attempt completed. Check its status below.");
        } catch (ValidationException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/reports";
    }
}
