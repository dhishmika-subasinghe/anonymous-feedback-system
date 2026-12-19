package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.Lecturer;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.LecturerRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LecturerServiceTest {
    private final Map<Long, Lecturer> store = new LinkedHashMap<>();

    private final LecturerService service = new LecturerService(new LecturerRepository() {
        @Override public Lecturer save(Lecturer item) {
            if (item.getId() == 0) item.setId(store.size() + 1);
            store.put(item.getId(), item);
            return item;
        }
        @Override public Lecturer findById(Long id) { return store.get(id); }
        @Override public List<Lecturer> findAll() { return new ArrayList<>(store.values()); }
        @Override public boolean deleteById(Long id) { return store.remove(id) != null; }
    });

    @Test
    void rejectsSameEmailInDifferentCase() {
        service.create("First", "lic@example.test");
        assertThrows(ValidationException.class, () -> service.create("Second", "LIC@example.test"));
        assertEquals(1, service.listAll().size());
    }

    @Test
    void lecturerCanKeepOwnEmailWhenRenamed() {
        long id = service.create("First", "lic@example.test").getId();
        assertEquals("Renamed", service.update(id, "Renamed", "lic@example.test").getName());
    }

    @Test
    void rejectsInvalidEmail() {
        assertThrows(ValidationException.class, () -> service.create("First", "bad-email"));
    }
}
