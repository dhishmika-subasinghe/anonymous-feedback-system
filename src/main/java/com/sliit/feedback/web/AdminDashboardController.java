package com.sliit.feedback.web;

import com.sliit.feedback.analysis.AnalysisService;
import com.sliit.feedback.domain.report.DeliveryStatus;
import com.sliit.feedback.domain.report.Report;
import com.sliit.feedback.domain.report.ReportStatus;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.repository.ReportRepository;
import com.sliit.feedback.service.LecturerService;
import com.sliit.feedback.service.ModuleService;
import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.SemesterService;
import com.sliit.feedback.service.SessionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.List;

/** Provides an Administrator overview of system records and work that needs attention. */
@Controller
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {
    private final ModuleService modules;
    private final LecturerService lecturers;
    private final SemesterService semesters;
    private final QuestionService questions;
    private final SessionService sessions;
    private final ReportRepository reports;
    private final AnalysisService analysis;

    /** Creates the dashboard with the services used by the administration pages.
     * @param modules academic module service
     * @param lecturers lecturer contact service
     * @param semesters semester service
     * @param questions question bank service
     * @param sessions feedback session service
     * @param reports report storage
     * @param analysis session analysis and withheld-report information
     */
    public AdminDashboardController(ModuleService modules, LecturerService lecturers,
                                     SemesterService semesters, QuestionService questions,
                                     SessionService sessions, ReportRepository reports,
                                     AnalysisService analysis) {
        this.modules = modules;
        this.lecturers = lecturers;
        this.semesters = semesters;
        this.questions = questions;
        this.sessions = sessions;
        this.reports = reports;
        this.analysis = analysis;
    }

    /** Shows summary cards, recent sessions, and workflow alerts.
     * @param model values shown by the dashboard
     * @return the Administrator dashboard template
     */
    @GetMapping
    public String dashboard(Model model) {
        List<FeedbackSession> allSessions = sessions.listAll();
        List<Report> allReports = reports.findAll();
        List<Report> pendingReports = allReports.stream()
                .filter(report -> report.getStatus() == ReportStatus.PENDING_APPROVAL).toList();
        List<Report> deliveryAlerts = allReports.stream()
                .filter(report -> report.getStatus() == ReportStatus.APPROVED
                        && (report.getDeliveryStatus() == DeliveryStatus.FAILED
                        || report.getDeliveryStatus() == DeliveryStatus.RETRYING)).toList();

        model.addAttribute("moduleCount", modules.listAll().size());
        model.addAttribute("lecturerCount", lecturers.listAll().size());
        model.addAttribute("semesterCount", semesters.listAll().size());
        model.addAttribute("questionCount", questions.listAll().size());
        model.addAttribute("activeQuestionCount", questions.listActive().size());
        model.addAttribute("sessionCount", allSessions.size());
        model.addAttribute("openSessionCount", countSessions(allSessions, SessionStatus.OPEN));
        model.addAttribute("scheduledSessionCount", countSessions(allSessions, SessionStatus.SCHEDULED));
        model.addAttribute("reportCount", allReports.size());
        model.addAttribute("pendingReports", pendingReports);
        model.addAttribute("deliveryAlerts", deliveryAlerts);
        model.addAttribute("withheldReports", analysis.findWithheldReports());
        model.addAttribute("recentSessions", allSessions.stream()
                .sorted(Comparator.comparingLong(FeedbackSession::getId).reversed())
                .limit(5).toList());
        return "admin/dashboard";
    }

    private long countSessions(List<FeedbackSession> sessions, SessionStatus status) {
        return sessions.stream().filter(session -> session.getStatus() == status).count();
    }
}
