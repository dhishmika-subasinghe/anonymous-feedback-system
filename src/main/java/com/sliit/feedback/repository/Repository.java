package com.sliit.feedback.repository;

import java.util.List;

/**
 * Common operations for storing and retrieving domain objects.
 *
 * @param <T> type of object stored
 * @param <ID> identifier type used to find the object
 */
public interface Repository<T, ID> {

    /** Saves a new object or updates an object with an existing identifier. */
    T save(T entity);

    /** Finds an object by id, or returns {@code null} when it does not exist. */
    T findById(ID id);

    /** Returns all stored objects. */
    List<T> findAll();

    /** Removes the object with this id, returning whether one was removed. */
    boolean deleteById(ID id);
}
