package com.sliit.feedback.domain.session;

import com.sliit.feedback.exception.ValidationException;

import java.util.Locale;

/** A module that can receive anonymous feedback. */
public class Module {

    private long id;
    private String code;
    private String name;

    /** Creates a module with its code and display name.
     * @param id saved module id, or 0 before saving
     * @param code module code
     * @param name module display name
     */
    public Module(long id, String code, String name) {
        setId(id);
        setCode(code);
        setName(name);
    }

    /** Gets the saved module id.
     * @return the module id, or 0 before saving
     */
    public long getId() {
        return id;
    }

    /** Sets a non-negative module id.
     * @param id saved module id
     * @throws ValidationException when the id is negative
     */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("Module id cannot be negative");
        }
        this.id = id;
    }

    /** Gets the uppercase module code.
     * @return the module code
     */
    public String getCode() {
        return code;
    }

    /** Sets a non-empty module code.
     * @param code module code to store
     * @throws ValidationException when the code is blank or too long
     */
    public void setCode(String code) {
        if (code == null || code.trim().isEmpty() || code.trim().length() > 20) {
            throw new ValidationException("Module code must contain 1 to 20 characters");
        }
        this.code = code.trim().toUpperCase(Locale.ROOT);
    }

    /** Gets the module display name.
     * @return the module name
     */
    public String getName() {
        return name;
    }

    /** Sets a non-empty module display name.
     * @param name module display name to store
     * @throws ValidationException when the name is blank or too long
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 120) {
            throw new ValidationException("Module name must contain 1 to 120 characters");
        }
        this.name = name.trim();
    }
}
