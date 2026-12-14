package com.sliit.feedback.repository;

import com.sliit.feedback.domain.response.Response;

import java.util.List;

/** Storage operations for anonymous answers, with no access-code lookup key. */
public interface ResponseRepository {
    /** Saves the response with a random internal id and date-only timestamp. */
    void save(Response response);

    /** Returns one session's responses in a newly randomized order. */
    List<Response> findBySessionShuffled(long sessionId);

    /** Counts responses for a session without exposing respondent identities. */
    long countBySessionId(long sessionId);
}
