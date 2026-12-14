package com.sliit.feedback.repository.memory;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.repository.QuestionRepository;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

/** Keeps the questions in a list in memory. The data is lost when the program stops. */
@Repository
@Profile("memory")
public class InMemoryQuestionRepository implements QuestionRepository {

    /** Creates an empty in-memory question store. */
    public InMemoryQuestionRepository() { }

    private List<Question> questions = new ArrayList<>();
    private long nextId = 1;

    @Override
    public synchronized Question save(Question question) {
        if (question.getId() == 0) {
            // new question: give it an id and add it to the list
            question.setId(nextId);
            nextId++;
            questions.add(question);
        } else {
            // old question: replace the one that has the same id
            for (int i = 0; i < questions.size(); i++) {
                if (questions.get(i).getId() == question.getId()) {
                    questions.set(i, question);
                }
            }
        }
        return question;
    }

    @Override
    public synchronized Question findById(Long id) {
        for (Question question : questions) {
            if (question.getId() == id) {
                return question;
            }
        }
        return null;   // not found
    }

    @Override
    public synchronized List<Question> findAll() {
        return new ArrayList<>(questions);   // a copy
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        return questions.removeIf(question -> question.getId() == id);
    }
}
