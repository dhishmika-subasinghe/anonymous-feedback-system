package com.sliit.feedback.repository;

import com.sliit.feedback.domain.question.RatingQuestion;
import com.sliit.feedback.repository.memory.InMemoryQuestionRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryContractTest {

    @Test
    void savesFindsAndDeletesQuestionThroughGenericContract() {
        Repository<com.sliit.feedback.domain.question.Question, Long> repository =
                new InMemoryQuestionRepository();
        RatingQuestion question = new RatingQuestion("How clear was the lecture?", true);

        repository.save(question);

        assertEquals(question, repository.findById(question.getId()));
        assertEquals(1, repository.findAll().size());
        assertTrue(repository.deleteById(question.getId()));
        assertFalse(repository.deleteById(question.getId()));
        assertNull(repository.findById(question.getId()));
    }
}
