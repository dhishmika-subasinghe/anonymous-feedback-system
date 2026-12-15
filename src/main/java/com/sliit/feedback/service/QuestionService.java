package com.sliit.feedback.service;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.question.QuestionFactory;
import com.sliit.feedback.demo.StandardFormTemplate;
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

    /**
     * Creates the service with the repository used to save and load questions.
     *
     * @param repository question storage
     */
    public QuestionService(QuestionRepository repository) {
        this.repository = repository;
    }

    /** Adds missing standard form questions without duplicating or reactivating existing entries.
     * @return number of questions added
     */
    public synchronized int loadStandardForm() {
        List<Question> existing = new ArrayList<>(repository.findAll());
        int added = 0;
        for (StandardFormTemplate.Item item : StandardFormTemplate.questions()) {
            boolean present = existing.stream().anyMatch(question ->
                    question.getText().equalsIgnoreCase(item.text()) && question.getType().equals(item.type())
                            && question.getSection().equals(item.section()));
            if (!present) {
                existing.add(add(item.type(), item.text(), item.mandatory(), item.options(), item.section()));
                added++;
            }
        }
        return added;
    }

    /**
     * Creates the requested question type and saves it.
     *
     * @param type RATING, TEXT or MULTIPLE_CHOICE
     * @param text text shown on the feedback form
     * @param mandatory whether an answer is required
     * @param optionsText choices for a multiple-choice question
     * @return the saved question
     * @throws com.sliit.feedback.exception.ValidationException when the question data is invalid
     */
    public Question add(String type, String text, boolean mandatory, String optionsText) {
        return add(type, text, mandatory, optionsText, "GENERAL");
    }

    /** Creates and saves a question in the selected report section.
     * @param type RATING, TEXT or MULTIPLE_CHOICE
     * @param text text shown on the feedback form
     * @param mandatory whether an answer is required
     * @param optionsText choices for a multiple-choice question
     * @param section label used to group this question in report scores
     * @return the saved question
     * @throws com.sliit.feedback.exception.ValidationException when the question data is invalid
     */
    public Question add(String type, String text, boolean mandatory, String optionsText, String section) {
        Question question = QuestionFactory.create(type, text, mandatory, optionsText, section);
        return repository.save(question);
    }

    /**
     * Changes a question's text and whether an answer is required.
     *
     * @param id id of the question to edit
     * @param newText replacement question text
     * @param mandatory whether an answer is required
     * @return the saved question
     * @throws QuestionNotFoundException when the id does not exist
     */
    public Question edit(long id, String newText, boolean mandatory) {
        Question question = getById(id);
        return edit(id, newText, mandatory, question.getSection());
    }

    /** Changes a question's text, mandatory setting, and report section.
     * @param id id of the question to edit
     * @param newText replacement question text
     * @param mandatory whether an answer is required
     * @param section replacement report section label
     * @return the saved question
     * @throws QuestionNotFoundException when the id does not exist
     * @throws com.sliit.feedback.exception.ValidationException when the new text or section is invalid
     */
    public Question edit(long id, String newText, boolean mandatory, String section) {
        Question question = getById(id);
        question.setText(newText);
        question.setMandatory(mandatory);
        question.setSection(section);
        return repository.save(question);
    }

    /**
     * Hides a question from new sessions without deleting it.
     *
     * @param id id of the question to deactivate
     * @throws QuestionNotFoundException when the id does not exist
     */
    public void deactivate(long id) {
        Question question = getById(id);
        question.deactivate();
        repository.save(question);
    }

    /**
     * Finds a question by id.
     *
     * @param id id of the question
     * @return the matching question
     * @throws QuestionNotFoundException when the id does not exist
     */
    public Question getById(long id) {
        Question question = repository.findById(id);
        if (question == null) {
            throw new QuestionNotFoundException(id);
        }
        return question;
    }

    /**
     * Gets every saved question, including inactive questions.
     *
     * @return all saved questions
     */
    public List<Question> listAll() {
        return repository.findAll();
    }

    /**
     * Gets only questions that can still be selected for a new session.
     *
     * @return active questions
     */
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
