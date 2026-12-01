package com.sliit.feedback.repository.memory;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.repository.QuestionRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Temporary storage in memory (lost when the app stops). It will be replaced by a
 * JDBC repository when the database layer is ready.
 */
@Repository
public class InMemoryQuestionRepository implements QuestionRepository {

    private final Map<Long, Question> store = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public synchronized Question save(Question question) {
        if (question.getId() == 0) {
            question.setId(nextId++);
        }
        store.put(question.getId(), question);
        return question;
    }

    @Override
    public synchronized Optional<Question> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized List<Question> findAll() {
        return new ArrayList<>(store.values());
    }
}
