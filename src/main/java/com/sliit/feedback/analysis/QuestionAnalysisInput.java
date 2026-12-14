package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.Question;

import java.util.List;

/**
 * One question and its anonymous answer texts, without response or student identifiers.
 *
 * @param question question metadata and validation rules
 * @param answers anonymous answer text values for that question
 */
public record QuestionAnalysisInput(Question question, List<String> answers) {
    /** Copies answer texts to keep the analysis input stable. */
    public QuestionAnalysisInput {
        if (question == null) throw new IllegalArgumentException("Question is required");
        answers = answers == null ? List.of() : List.copyOf(answers);
    }
}
