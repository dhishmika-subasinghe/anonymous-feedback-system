package com.sliit.feedback.repository;

import java.util.List;

/**
 * Common operations for storing and retrieving domain objects.
 *
 * @param <T> type of object stored
 * @param <ID> identifier type used to find the object
 */
public interface Repository<T, ID> {

    /** Saves a new object or updates an object with an existing identifier.
     * @param entity object to store
     * @return the saved object, including its assigned identifier
     */
    T save(T entity);

    /** Finds an object by id, or returns {@code null} when it does not exist.
     * @param id identifier to find
     * @return the matching object, or null when absent
     */
    T findById(ID id);

    /** Returns all stored objects.
     * @return all objects in the repository
     */
    List<T> findAll();

    /** Removes the object with this id, returning whether one was removed.
     * @param id identifier of the object to remove
     * @return true when an object was removed, otherwise false
     */
    boolean deleteById(ID id);
}
