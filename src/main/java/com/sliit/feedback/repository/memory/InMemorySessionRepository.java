package com.sliit.feedback.repository.memory;

import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.repository.SessionRepository;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

/** Keeps the sessions in a list in memory. The data is lost when the program stops. */
@Repository
@Profile("memory")
public class InMemorySessionRepository implements SessionRepository {

    /** Creates an empty in-memory session store. */
    public InMemorySessionRepository() { }

    private List<FeedbackSession> sessions = new ArrayList<>();
    private long nextId = 1;

    @Override
    public synchronized FeedbackSession save(FeedbackSession session) {
        if (session.getId() == 0) {
            session.setId(nextId);
            nextId++;
            sessions.add(session);
        } else {
            for (int i = 0; i < sessions.size(); i++) {
                if (sessions.get(i).getId() == session.getId()) {
                    sessions.set(i, session);
                }
            }
        }
        return session;
    }

    @Override
    public synchronized FeedbackSession findById(Long id) {
        for (FeedbackSession session : sessions) {
            if (session.getId() == id) {
                return session;
            }
        }
        return null;   // not found
    }

    @Override
    public synchronized List<FeedbackSession> findAll() {
        return new ArrayList<>(sessions);
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        return sessions.removeIf(session -> session.getId() == id);
    }
}
