package com.sliit.feedback.service;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.QuestionFactory;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business rules for the question set (FR8): add, edit, deactivate.
 * Assigning questions to a session will be added in T28.
 */
@Service
public class QuestionService {

    private final QuestionRepository repository;

    public QuestionService(QuestionRepository repository) {
        this.repository = repository;
    }

    /** Creates and saves a new question. */
    public Question add(String type, String text, boolean mandatory, String optionsText) {
        Question question = QuestionFactory.create(type, text, mandatory, optionsText);
        return repository.save(question);
    }

    /** Changes the text and mandatory flag of an existing question. */
    public Question edit(long id, String newText, boolean mandatory) {
        Question question = getById(id);
        question.setText(newText);
        question.setMandatory(mandatory);
        return repository.save(question);
    }

    /** Deactivates a question (it is kept, but not used in new sessions). */
    public void deactivate(long id) {
        Question question = getById(id);
        question.deactivate();
        repository.save(question);
    }

    public Question getById(long id) {
        return repository.findById(id).orElseThrow(() -> new QuestionNotFoundException(id));
    }

    public List<Question> listAll() {
        return repository.findAll();
    }

    public List<Question> listActive() {
        return repository.findAll().stream().filter(Question::isActive).toList();
    }
}
