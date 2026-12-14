package com.sliit.feedback.domain.session;

import com.sliit.feedback.exception.ValidationException;

import java.util.Locale;

/** A module that can receive anonymous feedback. */
public class Module {

    private long id;
    private String code;
    private String name;

    /** Creates a module with its code and display name. */
    public Module(long id, String code, String name) {
        setId(id);
        setCode(code);
        setName(name);
    }

    /** @return saved module id, or 0 before saving */
    public long getId() {
        return id;
    }

    /** Sets a non-negative module id. */
    public void setId(long id) {
        if (id < 0) {
            throw new ValidationException("Module id cannot be negative");
        }
        this.id = id;
    }

    /** @return the uppercase module code */
    public String getCode() {
        return code;
    }

    /** Sets a non-empty module code. */
    public void setCode(String code) {
        if (code == null || code.trim().isEmpty() || code.trim().length() > 20) {
            throw new ValidationException("Module code must contain 1 to 20 characters");
        }
        this.code = code.trim().toUpperCase(Locale.ROOT);
    }

    /** @return the module display name */
    public String getName() {
        return name;
    }

    /** Sets a non-empty module display name. */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 120) {
            throw new ValidationException("Module name must contain 1 to 120 characters");
        }
        this.name = name.trim();
    }
}
