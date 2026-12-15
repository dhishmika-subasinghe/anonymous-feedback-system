package com.sliit.feedback.service;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.memory.InMemoryQuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestionServiceTest {

    private QuestionService service;

    @BeforeEach
    void setUp() {
        service = new QuestionService(new InMemoryQuestionRepository());
    }

    @Test
    void standardFormLoadsOnceWithoutDuplicatingQuestions() {
        assertEquals(23, service.loadStandardForm());
        assertEquals(0, service.loadStandardForm());
        assertEquals(23, service.listAll().size());
        assertEquals(8, service.listAll().stream()
                .filter(q -> q.getType().equals("RATING") && q.getSection().equals("LECTURER")).count());
        assertEquals(3, service.listAll().stream()
                .filter(q -> q.getType().equals("RATING") && q.getSection().equals("MODULE")).count());
    }

    @Test
    void addGivesIdAndStoresQuestion() {
        Question q = service.add("RATING", "Explains well?", true, null);
        assertTrue(q.getId() > 0);
        assertEquals(1, service.listAll().size());
        assertEquals("RATING", service.getById(q.getId()).getType());
    }

    @Test
    void addWithUnknownTypeFails() {
        assertThrows(ValidationException.class, () -> service.add("VIDEO", "Hi", true, null));
    }

    @Test
    void addMultipleChoiceParsesOptions() {
        Question q = service.add("MULTIPLE_CHOICE", "Workload?", true, "Light, Appropriate\nHeavy");
        assertEquals("Options: Light, Appropriate, Heavy", q.getDetails());
    }

    @Test
    void editChangesTextAndMandatory() {
        Question q = service.add("TEXT", "Comments", true, null);
        service.edit(q.getId(), "Any comments?", false);
        Question updated = service.getById(q.getId());
        assertEquals("Any comments?", updated.getText());
        assertFalse(updated.isMandatory());
    }

    @Test
    void editWithEmptyTextFails() {
        Question q = service.add("TEXT", "Comments", true, null);
        assertThrows(ValidationException.class, () -> service.edit(q.getId(), " ", true));
    }

    @Test
    void deactivateHidesFromActiveList() {
        Question q = service.add("RATING", "Explains well?", true, null);
        service.deactivate(q.getId());
        assertEquals(1, service.listAll().size());
        assertEquals(0, service.listActive().size());
    }

    @Test
    void unknownIdThrowsNotFound() {
        assertThrows(QuestionNotFoundException.class, () -> service.getById(99));
    }

    @Test
    void editWithUnknownIdThrowsNotFound() {
        assertThrows(QuestionNotFoundException.class, () -> service.edit(99, "New text", true));
    }

    @Test
    void deactivateWithUnknownIdThrowsNotFound() {
        assertThrows(QuestionNotFoundException.class, () -> service.deactivate(99));
    }
}
