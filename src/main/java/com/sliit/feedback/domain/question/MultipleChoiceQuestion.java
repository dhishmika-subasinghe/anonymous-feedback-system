package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;

/** A question where the student picks one of the given options. */
public class MultipleChoiceQuestion extends Question {

    private ArrayList<String> options = new ArrayList<>();

    /**
     * Creates a multiple-choice question with at least two different options.
     *
     * @param text the question shown on the form
     * @param mandatory whether an answer is required
     * @param optionList the choices students can select
     * @throws ValidationException when there are too few, empty or repeated options
     */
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

    /**
     * Gets a copy of the choices, so callers cannot change the stored list.
     *
     * @return a copy of the choices
     */
    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    /** @return the type name used for multiple-choice questions */
    @Override
    public String getType() {
        return "MULTIPLE_CHOICE";
    }

    /** @return the question's choices as readable text */
    @Override
    public String getDetails() {
        return "Options: " + String.join(", ", options);
    }

    /**
     * Checks that a non-empty answer matches one of the choices.
     *
     * @param answer answer text to check
     * @throws ValidationException when a required answer is missing or is not a choice
     */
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
