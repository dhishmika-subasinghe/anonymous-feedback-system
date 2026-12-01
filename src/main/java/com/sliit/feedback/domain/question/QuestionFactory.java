package com.sliit.feedback.domain.question;

import com.sliit.feedback.exception.ValidationException;

import java.util.Arrays;
import java.util.List;

/**
 * Factory pattern: the rest of the program asks for a question by type name and
 * does not need to know which subclass is created.
 */
public final class QuestionFactory {

    private QuestionFactory() {
    }

    /**
     * @param type        RATING, MULTIPLE_CHOICE or TEXT
     * @param optionsText options separated by commas or new lines (only used for MULTIPLE_CHOICE)
     * @throws ValidationException if the type is unknown or the data is invalid
     */
    public static Question create(String type, String text, boolean mandatory, String optionsText) {
        String t = type == null ? "" : type.trim().toUpperCase();
        return switch (t) {
            case "RATING" -> new RatingQuestion(text, mandatory);
            case "MULTIPLE_CHOICE" -> new MultipleChoiceQuestion(text, mandatory, parseOptions(optionsText));
            case "TEXT" -> new TextQuestion(text, mandatory);
            default -> throw new ValidationException("Unknown question type: " + type);
        };
    }

    private static List<String> parseOptions(String optionsText) {
        if (optionsText == null) {
            return List.of();
        }
        return Arrays.stream(optionsText.split("[,\\n]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
