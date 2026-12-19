package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.Module;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.ModuleRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleServiceTest {
    private final Map<Long, Module> store = new LinkedHashMap<>();

    private final ModuleService service = new ModuleService(new ModuleRepository() {
        @Override public Module save(Module item) {
            if (item.getId() == 0) item.setId(store.size() + 1);
            store.put(item.getId(), item);
            return item;
        }
        @Override public Module findById(Long id) { return store.get(id); }
        @Override public List<Module> findAll() { return new ArrayList<>(store.values()); }
        @Override public boolean deleteById(Long id) { return store.remove(id) != null; }
    });

    @Test
    void savesCodeInUpperCase() {
        assertEquals("EC2943", service.create(" ec2943 ", "OOP").getCode());
    }

    @Test
    void rejectsCodeWithSpacesOrSymbols() {
        assertThrows(ValidationException.class, () -> service.create("EC 2943", "OOP"));
        assertThrows(ValidationException.class, () -> service.create("EC@2943", "OOP"));
        assertTrue(service.listAll().isEmpty());
    }

    @Test
    void rejectsUpdateOfMissingModule() {
        assertThrows(ValidationException.class, () -> service.update(99, "EC2943", "OOP"));
    }
}
