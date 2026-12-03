package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory pattern: other classes just say the type name ("RATING", "TEXT" ...)
 * and this class creates the correct object. They do not need to know
 * which child class is used.
 */
public class QuestionFactory {

    public static Question create(String type, String text, boolean mandatory, String optionsText) {
        if (type == null) {
            throw new ValidationException("Question type is required");
        }

        String t = type.trim().toUpperCase();

        if (t.equals("RATING")) {
            return new RatingQuestion(text, mandatory);
        } else if (t.equals("TEXT")) {
            return new TextQuestion(text, mandatory);
        } else if (t.equals("MULTIPLE_CHOICE")) {
            return new MultipleChoiceQuestion(text, mandatory, splitOptions(optionsText));
        } else {
            throw new ValidationException("Unknown question type: " + type);
        }
    }

    /** Turns "Light, Heavy" (or one option per line) into a list of options. */
    private static List<String> splitOptions(String optionsText) {
        List<String> result = new ArrayList<>();
        if (optionsText == null) {
            return result;
        }
        String[] parts = optionsText.split("[,\n]");
        for (String part : parts) {
            String option = part.trim();
            if (!option.isEmpty()) {
                result.add(option);
            }
        }
        return result;
    }
}
