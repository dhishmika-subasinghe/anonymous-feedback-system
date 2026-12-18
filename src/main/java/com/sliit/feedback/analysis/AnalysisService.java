package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.response.Answer;
import com.sliit.feedback.domain.response.Response;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.observer.SessionClosedListener;
import com.sliit.feedback.repository.QuestionRepository;
import com.sliit.feedback.repository.ResponseRepository;
import com.sliit.feedback.service.SessionScheduler;
import com.sliit.feedback.service.ReportPreparationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Builds anonymous analysis as soon as the scheduler closes a session. */
@Service
public class AnalysisService implements SessionClosedListener {
    private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);

    private final ResponseRepository responses;
    private final QuestionRepository questions;
    private final List<QuestionAnalysisStrategy> strategies;
    private final AnalysisSummaryCalculator summaryCalculator;
    private final InsightAnalyzer insightAnalyzer;
    private final MinResponseChecker minResponseChecker;
    private final ReportPreparationService reportPreparation;
    private final Map<Long, SessionAnalysis> completed = new ConcurrentHashMap<>();

    /** Registers the analysis listener and connects repositories and analysis strategies.
     * @param scheduler session scheduler that notifies this listener when a session closes
     * @param responses repository containing anonymous answers
     * @param questions repository containing the selected questions
     * @param strategies analysis handlers for the question types
     * @param summaryCalculator calculator for response counts and scores
     * @param insightAnalyzer analyzer that summarizes strengths and improvements
     * @param minResponseChecker checker for the minimum-response rule
     * @param reportPreparation service that prepares eligible reports
     */
    public AnalysisService(SessionScheduler scheduler, ResponseRepository responses,
                           QuestionRepository questions, List<QuestionAnalysisStrategy> strategies,
                           AnalysisSummaryCalculator summaryCalculator, InsightAnalyzer insightAnalyzer,
                           MinResponseChecker minResponseChecker, ReportPreparationService reportPreparation) {
        this.responses = responses;
        this.questions = questions;
        this.strategies = List.copyOf(strategies);
        this.summaryCalculator = summaryCalculator;
        this.insightAnalyzer = insightAnalyzer;
        this.minResponseChecker = minResponseChecker;
        this.reportPreparation = reportPreparation;
        scheduler.addListener(this);
    }

    /** Analyzes only the selected questions and never exposes response identifiers. */
    @Override
    public void onSessionClosed(FeedbackSession session) {
        SessionAnalysis analysis = analyze(session);
        completed.put(session.getId(), analysis);
        reportPreparation.prepare(analysis);
        log.info("Completed anonymous analysis for session {} with {} responses", session.getId(), analysis.reportReadiness().responseCount());
        if (!analysis.reportReadiness().eligible()) {
            log.warn("Administrator attention: session {} has {} responses; {} required. No report should be created.",
                    session.getId(), analysis.reportReadiness().responseCount(), analysis.reportReadiness().requiredResponses());
        }
    }

    /** Recalculates aggregate results without creating or submitting a report.
     * @param session closed session to analyze
     * @return anonymous analysis for the session
     */
    public SessionAnalysis analyze(FeedbackSession session) {
        long responseCount = responses.countBySessionId(session.getId());
        List<Response> anonymousResponses = responses.findBySessionShuffled(session.getId());
        Map<Long, List<String>> answersByQuestion = new LinkedHashMap<>();
        for (Long questionId : session.getQuestionIds()) answersByQuestion.put(questionId, new ArrayList<>());
        for (Response response : anonymousResponses) {
            for (Answer answer : response.getAnswers()) {
                List<String> values = answersByQuestion.get(Long.valueOf(answer.getQuestionId()));
                if (values != null && !answer.getAnswerValue().isBlank()) values.add(answer.getAnswerValue());
            }
        }

        List<QuestionAnalysisResult> results = new ArrayList<>();
        for (Map.Entry<Long, List<String>> entry : answersByQuestion.entrySet()) {
            Question question = questions.findById(entry.getKey());
            if (question == null) {
                log.warn("Question {} for closed session {} is missing; skipping it", entry.getKey(), session.getId());
                continue;
            }
            QuestionAnalysisStrategy strategy = strategies.stream().filter(item -> item.supports(question))
                    .findFirst().orElseThrow(() -> new IllegalStateException("No analysis strategy for question type " + question.getType()));
            results.add(strategy.analyze(new QuestionAnalysisInput(question, entry.getValue())));
        }

        AnalysisSummary summary = summaryCalculator.calculate(results, responseCount, session.getEnrolment());
        FeedbackInsights insights = insightAnalyzer.analyze(results, summary);
        ReportReadiness readiness = minResponseChecker.check(session, responseCount);
        SessionAnalysis analysis = new SessionAnalysis(session.getId(), session.getModuleCode(),
                session.getModuleName(), session.getLecturerName(), session.getSemester(),
                LocalDateTime.now(), summary, results, insights, readiness);
        return analysis;
    }

    /** Returns the analysis created in this running application instance, or null if absent.
     * @param sessionId id of the session to find
     * @return its analysis, or null if this instance has not analyzed it
     */
    public SessionAnalysis findCompleted(long sessionId) {
        return completed.get(sessionId);
    }

    /** Lists sessions that closed below the response minimum for the Administrator dashboard.
     * @return sessions whose reports were withheld for too few responses
     */
    public List<SessionAnalysis> findWithheldReports() {
        return completed.values().stream().filter(item -> !item.reportReadiness().eligible())
                .sorted(java.util.Comparator.comparing(SessionAnalysis::closedAt).reversed()).toList();
    }
}
