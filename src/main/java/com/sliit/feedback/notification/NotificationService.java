package com.sliit.feedback.notification;

/**
 * Sends a notification through a replaceable delivery mechanism.
 *
 * @param <T> type of the notification payload
 */
@FunctionalInterface
public interface NotificationService<T> {

    /** Sends the supplied notification.
     * @param notification payload to deliver
     */
    void send(T notification);
}
