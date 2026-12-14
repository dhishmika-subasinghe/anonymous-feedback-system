package com.sliit.feedback.repository;

import com.sliit.feedback.domain.response.Response;

import java.util.List;

/** Storage operations for anonymous answers, with no access-code lookup key. */
public interface ResponseRepository {
    /** Saves the response with a random internal id and date-only timestamp.
     * @param response anonymous response to store
     */
    void save(Response response);

    /** Returns one session's responses in a newly randomized order.
     * @param sessionId id of the session
     * @return responses for the session in random order
     */
    List<Response> findBySessionShuffled(long sessionId);

    /** Counts responses for a session without exposing respondent identities.
     * @param sessionId id of the session
     * @return number of stored responses
     */
    long countBySessionId(long sessionId);
}
