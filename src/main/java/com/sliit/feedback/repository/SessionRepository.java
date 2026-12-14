package com.sliit.feedback.repository;

import com.sliit.feedback.domain.session.FeedbackSession;

import java.util.List;

/** What we can do with stored sessions. Memory now, SQL database later. */
public interface SessionRepository extends Repository<FeedbackSession, Long> {

    /** Saves a new session (gives it an id) or updates an old one. */
}
