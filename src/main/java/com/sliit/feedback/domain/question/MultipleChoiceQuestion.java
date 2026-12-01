package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

import java.util.HashSet;
import java.util.List;

/** A question where the student picks one of several options. */
public class MultipleChoiceQuestion extends Question {

    private final List<String> options;   // immutable copy, cannot be changed from outside

    /**
     * @param options at least two different, non-empty choices
     */
    public MultipleChoiceQuestion(String text, boolean mandatory, List<String> options) {
        super(text, mandatory);
        if (options == null || options.size() < 2) {
            throw new ValidationException("A multiple choice question needs at least 2 options");
        }
        List<String> cleaned = options.stream().map(o -> o == null ? "" : o.trim()).toList();
        if (cleaned.stream().anyMatch(String::isEmpty)) {
            throw new ValidationException("Options must not be empty");
        }
        if (new HashSet<>(cleaned).size() != cleaned.size()) {
            throw new ValidationException("Options must be different from each other");
        }
        this.options = List.copyOf(cleaned);
    }

    public List<String> getOptions() {
        return options;
    }

    @Override
    public String getType() {
        return "MULTIPLE_CHOICE";
    }

    @Override
    public String getDetails() {
        return "Options: " + String.join(", ", options);
    }

    @Override
    public void validateAnswer(String answer) {
        if (isEmptyOptional(answer)) {
            return;
        }
        if (!options.contains(answer.trim())) {
            throw new ValidationException("Please choose one of the given options");
        }
    }
}
