package de.jugmz.meetup;

/**
 * Mobilizon cannot be reached and the requested event is not cached.
 */
public class EventsUnavailableException extends RuntimeException {

    public EventsUnavailableException(String eventId) {
        super("Event '" + eventId + "' is not available, Mobilizon cannot be reached");
    }
}
