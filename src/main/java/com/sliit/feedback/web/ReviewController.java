package com.sliit.feedback.web;

import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.service.ApprovalService;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Dean's review queue for reports waiting for approval. */
@Controller
@RequestMapping("/dean/reports")
public class ReviewController {
    private final ReportRepository reports;
    private final ApprovalService approvals;

    /** Creates the Dean review controller with its storage and approval workflow.
     * @param reports repository used to load and read reports
     * @param approvals service that applies Dean decisions
     */
    public ReviewController(ReportRepository reports, ApprovalService approvals) {
        this.reports = reports;
        this.approvals = approvals;
    }

    /** Shows reports that are waiting for Dean review.
     * @param model values displayed by the review page
     * @return the Dean report-list page
     */
    @GetMapping
    public String pending(Model model) {
        model.addAttribute("reports", reports.findByStatus(ReportStatus.PENDING_APPROVAL));
        return "dean/reports/list";
    }

    /** Downloads a pending aggregate PDF for review.
     * @param id id of the report to download
     * @return the PDF response, or a not-found response when the file is unavailable
     * @throws IOException when the saved report file cannot be read
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<ByteArrayResource> pdf(@PathVariable long id) throws IOException {
        Report report = requirePending(id);
        if (report.getFilePath() == null) return ResponseEntity.notFound().build();
        Path path = Path.of(report.getFilePath()).toAbsolutePath().normalize();
        if (!Files.isRegularFile(path)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(path.getFileName().toString()).build().toString())
                .body(new ByteArrayResource(Files.readAllBytes(path)));
    }

    /** Records the Dean's approval and starts delivery.
     * @param id id of the report to approve
     * @param confirmed whether the Dean confirmed the review
     * @param session current Dean sign-in session
     * @param redirect messages shown after returning to the review queue
     * @return a redirect to the Dean report list
     */
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable long id, @RequestParam(defaultValue = "false") boolean confirmed,
                          HttpSession session, RedirectAttributes redirect) {
        try {
            if (!confirmed) throw new ValidationException("Confirm the report review before approving");
            approvals.approve(id, staffUserId(session));
            redirect.addFlashAttribute("message", "Report approved");
        } catch (ValidationException exception) { redirect.addFlashAttribute("error", exception.getMessage()); }
        return "redirect:/dean/reports";
    }

    /** Records a rejection reason for the Administrator.
     * @param id id of the report to return
     * @param comment explanation for the rejection
     * @param session current Dean sign-in session
     * @param redirect messages shown after returning to the review queue
     * @return a redirect to the Dean report list
     */
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable long id, @RequestParam String comment,
                         HttpSession session, RedirectAttributes redirect) {
        try {
            approvals.reject(id, staffUserId(session), comment);
            redirect.addFlashAttribute("message", "Report rejected and returned to the Administrator");
        } catch (ValidationException exception) { redirect.addFlashAttribute("error", exception.getMessage()); }
        return "redirect:/dean/reports";
    }

    private Report requirePending(long id) {
        Report report = reports.findById(id);
        if (report == null || report.getStatus() != ReportStatus.PENDING_APPROVAL) {
            throw new ValidationException("Pending report was not found");
        }
        return report;
    }

    private long staffUserId(HttpSession session) {
        Object id = session.getAttribute("staffUserId");
        if (!(id instanceof Number number)) throw new ValidationException("Dean session has expired");
        return number.longValue();
    }
}
