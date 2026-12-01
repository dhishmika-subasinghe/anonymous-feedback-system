package com.sliit.feedback.repository;

import com.sliit.feedback.domain.question.Question;

import java.util.List;
import java.util.Optional;

/**
 * Where questions are stored. The service only knows this interface, so the storage
 * can change (memory now, SQL database later) without touching the service.
 */
public interface QuestionRepository {

    /** Saves a new question (gives it an id) or updates an existing one. */
    Question save(Question question);

    Optional<Question> findById(long id);

    List<Question> findAll();
}
