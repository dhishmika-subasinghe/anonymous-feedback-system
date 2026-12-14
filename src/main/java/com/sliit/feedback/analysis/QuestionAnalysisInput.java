package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.Question;

import java.util.List;

/** One question and its anonymous answer texts, without response or student identifiers. */
public record QuestionAnalysisInput(Question question, List<String> answers) {
    /** Copies answer texts to keep the analysis input stable. */
    public QuestionAnalysisInput {
        if (question == null) throw new IllegalArgumentException("Question is required");
        answers = answers == null ? List.of() : List.copyOf(answers);
    }
}
