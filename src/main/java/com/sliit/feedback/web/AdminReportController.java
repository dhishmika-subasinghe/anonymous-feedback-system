package com.sliit.feedback.web;

import com.sliit.feedback.repository.ReportRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Lets administrators see workflow state and Dean rejection notes. */
@Controller
@RequestMapping("/admin/reports")
public class AdminReportController {
    private final ReportRepository reports;

    public AdminReportController(ReportRepository reports) { this.reports = reports; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("reports", reports.findAll());
        return "admin/reports/list";
    }
}
