package com.sliit.feedback.analysis;

import com.sliit.feedback.domain.question.MultipleChoiceQuestion;
import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

/** Strategy that counts selections for a multiple-choice question. */
@Service
public class MultipleChoiceAnalysis implements QuestionAnalysisStrategy {
    /** Creates the stateless multiple-choice strategy. */
    public MultipleChoiceAnalysis() { }

    @Override
    public boolean supports(Question question) { return question instanceof MultipleChoiceQuestion; }

    @Override
    public QuestionAnalysisResult analyze(QuestionAnalysisInput input) {
        if (!(input.question() instanceof MultipleChoiceQuestion question)) {
            throw new ValidationException("Multiple-choice analysis needs a multiple-choice question");
        }
        var counts = new LinkedHashMap<String, Long>();
        for (String option : question.getOptions()) counts.put(option, 0L);
        long answers = 0;
        for (String value : input.answers()) {
            if (value == null || value.isBlank()) continue;
            String cleaned = value.trim();
            if (!counts.containsKey(cleaned)) throw new ValidationException("Stored choice is not a question option");
            counts.put(cleaned, counts.get(cleaned) + 1);
            answers++;
        }
        return new QuestionAnalysisResult(question.getId(), question.getText(), question.getSection(), question.getType(),
                answers, Optional.empty(), counts, List.of());
    }
}
