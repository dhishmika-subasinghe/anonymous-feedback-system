package com.sliit.feedback.service;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.QuestionFactory;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * The rules for managing questions: add, edit, deactivate (FR8).
 * It uses the QuestionRepository interface to save and load.
 */
@Service
public class QuestionService {

    private final QuestionRepository repository;

    public QuestionService(QuestionRepository repository) {
        this.repository = repository;
    }

    /** Creates a new question and saves it. */
    public Question add(String type, String text, boolean mandatory, String optionsText) {
        Question question = QuestionFactory.create(type, text, mandatory, optionsText);
        return repository.save(question);
    }

    /** Changes the text and the mandatory setting of a question. */
    public Question edit(long id, String newText, boolean mandatory) {
        Question question = getById(id);
        question.setText(newText);
        question.setMandatory(mandatory);
        return repository.save(question);
    }

    /** Hides a question from new sessions. */
    public void deactivate(long id) {
        Question question = getById(id);
        question.deactivate();
        repository.save(question);
    }

    /** Finds a question or throws QuestionNotFoundException. */
    public Question getById(long id) {
        Question question = repository.findById(id);
        if (question == null) {
            throw new QuestionNotFoundException(id);
        }
        return question;
    }

    public List<Question> listAll() {
        return repository.findAll();
    }

    /** Only the questions that are still active. */
    public List<Question> listActive() {
        List<Question> result = new ArrayList<>();
        for (Question question : repository.findAll()) {
            if (question.isActive()) {
                result.add(question);
            }
        }
        return result;
    }
}
