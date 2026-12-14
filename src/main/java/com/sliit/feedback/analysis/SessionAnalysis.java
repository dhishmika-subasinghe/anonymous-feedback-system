package com.sliit.feedback.analysis;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Anonymous analysis output for one closed feedback session.
 *
 * @param sessionId internal feedback session identifier
 * @param moduleCode module code shown in the report
 * @param moduleName module name shown in the report
 * @param lecturerName LIC name shown in the report
 * @param semester semester label shown in the report
 * @param closedAt session close time
 * @param summary aggregate scores and response rate
 * @param questions per-question aggregate results
 * @param insights generated strengths and improvement points
 * @param reportReadiness privacy threshold decision
 */
public record SessionAnalysis(long sessionId, String moduleCode, String moduleName,
                              String lecturerName, String semester, LocalDateTime closedAt,
                              AnalysisSummary summary, List<QuestionAnalysisResult> questions,
                              FeedbackInsights insights, ReportReadiness reportReadiness) {
    /** Copies question results so the analysis snapshot remains stable. */
    public SessionAnalysis {
        questions = questions == null ? List.of() : List.copyOf(questions);
    }
}
