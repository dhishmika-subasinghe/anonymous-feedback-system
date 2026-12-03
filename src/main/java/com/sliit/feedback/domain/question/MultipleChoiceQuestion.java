package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;

/** A question where the student picks one of the given options. */
public class MultipleChoiceQuestion extends Question {

    private ArrayList<String> options = new ArrayList<>();

    public MultipleChoiceQuestion(String text, boolean mandatory, List<String> optionList) {
        super(text, mandatory);

        if (optionList == null || optionList.size() < 2) {
            throw new ValidationException("A multiple choice question needs at least 2 options");
        }

        // check every option, then keep it
        for (String option : optionList) {
            String cleaned = "";
            if (option != null) {
                cleaned = option.trim();
            }
            if (cleaned.isEmpty()) {
                throw new ValidationException("Options must not be empty");
            }
            if (options.contains(cleaned)) {
                throw new ValidationException("Options must be different from each other");
            }
            options.add(cleaned);
        }
    }

    /** Returns a copy, so other classes cannot change our list (encapsulation). */
    public List<String> getOptions() {
        return new ArrayList<>(options);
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
        if (answer == null || answer.trim().isEmpty()) {
            if (isMandatory()) {
                throw new ValidationException("This question is required");
            }
            return;
        }

        // the answer must be one of the options
        if (!options.contains(answer.trim())) {
            throw new ValidationException("Please choose one of the given options");
        }
    }
}
