package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.TextQuestion;
import com.sliit.feedback.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Strategy that collects non-empty comments for the separate comment analysis stage. */
@Service
public class TextAnalysis implements QuestionAnalysisStrategy {
    private final CommentAnalyzer commentAnalyzer;

    /** Creates the free-text strategy with its comment analyzer.
     * @param commentAnalyzer analyzer used to anonymize and summarize comments
     */
    public TextAnalysis(CommentAnalyzer commentAnalyzer) { this.commentAnalyzer = commentAnalyzer; }

    @Override
    public boolean supports(Question question) { return question instanceof TextQuestion; }

    @Override
    public QuestionAnalysisResult analyze(QuestionAnalysisInput input) {
        if (!(input.question() instanceof TextQuestion question)) {
            throw new ValidationException("Text analysis needs a free-text question");
        }
        List<String> comments = input.answers().stream().filter(value -> value != null && !value.isBlank())
                .map(String::trim).toList();
        CommentAnalysis analysis = commentAnalyzer.analyze(comments);
        return new QuestionAnalysisResult(question.getId(), question.getText(), question.getSection(), question.getType(),
                analysis.commentCount(), Optional.empty(), java.util.Map.of(), analysis.anonymizedComments(), Optional.of(analysis));
    }
}
