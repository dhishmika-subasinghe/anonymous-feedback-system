package com.sliit.feedback.notification;

/**
 * Sends a notification through a replaceable delivery mechanism.
 *
 * @param <T> type of the notification payload
 */
@FunctionalInterface
public interface NotificationService<T> {

    /** Sends the supplied notification. */
    void send(T notification);
}
