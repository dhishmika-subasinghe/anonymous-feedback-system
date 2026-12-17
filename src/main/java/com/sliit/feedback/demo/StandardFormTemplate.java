package com.sliit.feedback.demo;

import java.util.List;

/** Question set adapted from the supplied SLIIT feedback form version 1.3. */
public final class StandardFormTemplate {
    /** A question definition before it is saved in the question bank. */
    public record Item(String type, String text, String section, boolean mandatory, String options) { }

    private StandardFormTemplate() { }

    /** Returns the standard questions in form order. Rating values run from lowest to highest. */
    public static List<Item> questions() {
        return List.of(
                choice("Attendance for this module", "CONTEXT", "90% or above,70-89%,50-69%,20-49%,Below 20%"),
                choice("Expected grade for this module", "CONTEXT", "A,B,C,D,F"),
                choice("Workload of this module", "CONTEXT", "Too light,Appropriate,Too heavy"),
                rating("The lecturer explains concepts and relates them to practice", "LECTURER"),
                rating("The lecturer conducts organized and well planned sessions", "LECTURER"),
                rating("The lecturer makes students interested and motivated", "LECTURER"),
                rating("The lecturer encourages participation and gives effective feedback", "LECTURER"),
                rating("The lecturer responds to questions clearly and thoroughly", "LECTURER"),
                rating("The lecturer is available for student consultation", "LECTURER"),
                rating("The lecturer provides guidance and shares additional knowledge", "LECTURER"),
                rating("The lecturer comes to class on time", "LECTURER"),
                yesNo("An outline of the module sessions is given at the start"),
                yesNo("Each session relates to the previous session and the module"),
                yesNo("The lecturer uses language that is easy to understand"),
                yesNo("The lecturer's accent makes the lesson difficult to understand"),
                yesNo("The lecturer uses unfamiliar words that are difficult to understand"),
                yesNo("The lecturer speaks too quickly to follow"),
                yesNo("Important points are not repeated when needed"),
                text("Additional comments about the lecturer"),
                rating("Course materials and assignments are well prepared", "MODULE"),
                rating("Tutorial and lab activities are relevant to the lectures", "MODULE"),
                rating("Software, hardware and other resources are available when needed", "MODULE"),
                text("Additional comments about the module"));
    }

    private static Item rating(String text, String section) {
        return new Item("RATING", text, section, true, null);
    }

    private static Item choice(String text, String section, String options) {
        return new Item("MULTIPLE_CHOICE", text, section, true, options);
    }

    private static Item yesNo(String text) { return choice(text, "LECTURER", "Yes,No"); }

    private static Item text(String text) { return new Item("TEXT", text, "COMMENTS", false, null); }
}
