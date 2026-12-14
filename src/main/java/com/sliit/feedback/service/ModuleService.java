package com.sliit.feedback.service;

import com.sliit.feedback.domain.session.Module;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.repository.ModuleRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Applies validation and duplicate checks for module administration. */
@Service
public class ModuleService {
    private final ModuleRepository modules;

    /** Creates the service with module storage.
     * @param modules repository used to store and find modules
     */
    public ModuleService(ModuleRepository modules) { this.modules = modules; }

    /** Adds a module after validating its code and name.
     * @param code module code
     * @param name module name
     * @return the saved module
     * @throws ValidationException when the details are invalid or the code is already used
     */
    public Module create(String code, String name) {
        return save(new Module(0, code, name));
    }

    /** Updates an existing module.
     * @param id id of the module to update
     * @param code replacement module code
     * @param name replacement module name
     * @return the saved module
     * @throws ValidationException when the module is missing or the new details are invalid
     */
    public Module update(long id, String code, String name) {
        Module module = require(id);
        module.setCode(code);
        module.setName(name);
        return save(module);
    }

    /** Finds a module, or raises a validation message for a missing id.
     * @param id id of the module to find
     * @return the matching module
     * @throws ValidationException when the module does not exist
     */
    public Module require(long id) {
        Module module = modules.findById(id);
        if (module == null) throw new ValidationException("Module was not found");
        return module;
    }

    /** Lists modules in repository order.
     * @return all saved modules
     */
    public List<Module> listAll() { return modules.findAll(); }

    /** Deletes a module that is not referenced by a feedback session.
     * @param id id of the module to delete
     * @throws ValidationException when it is missing or used by a session
     */
    public void delete(long id) {
        try {
            if (!modules.deleteById(id)) throw new ValidationException("Module was not found");
        } catch (DataIntegrityViolationException exception) {
            throw new ValidationException("This module is used by a feedback session and cannot be deleted");
        }
    }

    private Module save(Module module) {
        try {
            return modules.save(module);
        } catch (DataIntegrityViolationException exception) {
            throw new ValidationException("Module code is already in use or the module is assigned to a session");
        }
    }
}
