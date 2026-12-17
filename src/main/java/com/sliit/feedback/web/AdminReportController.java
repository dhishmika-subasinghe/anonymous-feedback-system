package com.sliit.feedback.web;

import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.service.SessionService;
import com.sliit.feedback.service.ReportPreparationService;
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
    private final SessionService sessions;
    private final ReportPreparationService preparation;

    /** Creates the report status page with report, delivery, and analysis services.
     * @param reports repository used to load report states
     * @param delivery service that retries approved report delivery
     * @param analysis service that reports sessions withheld by the minimum
     * @param sessions service used to load closed sessions
     * @param preparation service that regenerates rejected reports
     */
    public AdminReportController(ReportRepository reports, ReportDeliveryService delivery, AnalysisService analysis,
                                 SessionService sessions, ReportPreparationService preparation) {
        this.sessions = sessions;
        this.preparation = preparation;
        this.reports = reports;
        this.delivery = delivery;
        this.analysis = analysis;
    }

    /** Shows report approval/delivery states and current withheld-session alerts.
     * @param model values displayed by the reports page
     * @return the Administrator report-list page
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("reports", reports.findAll());
        model.addAttribute("withheldReports", analysis.findWithheldReports());
        return "admin/reports/list";
    }

    /** Makes an Administrator-requested send attempt for an approved report.
     * @param id id of the report to retry
     * @param redirect status message shown after the attempt
     * @return a redirect to the Administrator report list
     */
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

    /** Regenerates a rejected report from the stored anonymous answers.
     * @param id rejected report id
     * @param redirect message shown on the report list
     * @return redirect to the report list
     */
    @PostMapping("/{id}/resubmit")
    public String resubmit(@PathVariable long id, RedirectAttributes redirect) {
        try {
            Report report = reports.findById(id);
            if (report == null || report.getStatus() != ReportStatus.REJECTED) {
                throw new ValidationException("Only rejected reports can be resubmitted");
            }
            var session = sessions.getById(report.getSessionId());
            if (session.getStatus() != SessionStatus.CLOSED) {
                throw new ValidationException("The session must be closed");
            }
            preparation.regenerateRejected(id, analysis.analyze(session));
            redirect.addFlashAttribute("message", "Report regenerated and submitted for review");
        } catch (ValidationException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/reports";
    }

}
