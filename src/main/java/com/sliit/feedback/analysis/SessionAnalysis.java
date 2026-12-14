package com.sliit.feedback.analysis;

import java.time.LocalDateTime;
import java.util.List;

/** Anonymous analysis output for one closed feedback session. */
public record SessionAnalysis(long sessionId, String moduleCode, String moduleName,
                              String lecturerName, String semester, LocalDateTime closedAt,
                              AnalysisSummary summary, List<QuestionAnalysisResult> questions,
                              FeedbackInsights insights, ReportReadiness reportReadiness) {
    /** Copies question results so the analysis snapshot remains stable. */
    public SessionAnalysis {
        questions = questions == null ? List.of() : List.copyOf(questions);
    }
}
