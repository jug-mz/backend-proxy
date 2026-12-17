package de.jugmz.meetup;

/**
 * Event class meant for the Frontend
 *
 * @param weekday   German name of the weekday the event starts on, e.g. "Mittwoch"
 * @param dayMonth  day and month the event starts on, e.g. "27.01."
 * @param time      time the event starts at, e.g. "18:30"
 * @param venueKnown whether the event has a physical address, otherwise {@code venue} is a placeholder
 * @param address   street and city of the venue, empty if unknown
 * @param speakers  names of the speakers joined for display, e.g. "Anna, Ben und Carla", empty if unknown
 */
public record EventDto(String id,
                       String name,
                       String speakers,
                       Integer rsvpLimit,
                       Integer openRsvp,
                       String status,
                       String eventDate,
                       String weekday,
                       String dayMonth,
                       String time,
                       String venue,
                       boolean venueKnown,
                       String address,
                       String link,
                       String iCalLink,
                       String details,
                       String summary,
                       String eventGroupName,
                       boolean isPartnerEvent) {
}
