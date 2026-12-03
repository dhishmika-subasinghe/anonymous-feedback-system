package com.sliit.feedback.repository;

import com.sliit.feedback.domain.session.FeedbackSession;

import java.util.List;

/** What we can do with stored sessions. Memory now, SQL database later. */
public interface SessionRepository {

    /** Saves a new session (gives it an id) or updates an old one. */
    FeedbackSession save(FeedbackSession session);

    /** Returns the session with this id, or null if there is none. */
    FeedbackSession findById(long id);

    List<FeedbackSession> findAll();
}
