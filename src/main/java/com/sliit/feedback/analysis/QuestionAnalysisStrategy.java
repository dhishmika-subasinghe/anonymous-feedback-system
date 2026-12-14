package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.Question;

/** A strategy that can analyse one concrete question type. */
public interface QuestionAnalysisStrategy extends AnalysisStrategy<QuestionAnalysisInput, QuestionAnalysisResult> {
    /** States whether this strategy can process the supplied question subtype.
     * @param question question to check
     * @return true when this strategy supports its type
     */
    boolean supports(Question question);
}
