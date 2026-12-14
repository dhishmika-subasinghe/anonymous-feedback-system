package com.sliit.feedback.repository;

import com.sliit.feedback.domain.question.Question;

import java.util.List;

/**
 * Says WHAT we can do with stored questions, not HOW it is stored.
 * Now the questions are kept in memory. Later we can write a version that uses
 * the SQL database, and the rest of the program does not change.
 */
public interface QuestionRepository extends Repository<Question, Long> {

    /** Saves a new question (gives it an id) or updates an old one. */
}
