package de.jugmz.mobilizon;

import de.jugmz.general.Texts;
import de.jugmz.meetup.EventDto;
import de.jugmz.mobilizon.model.Address;
import de.jugmz.mobilizon.model.Event;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Mapper for transforming Meetup API objects into DTO for our web application.
 */
@ApplicationScoped
public class MobilizonMapper {

    /**
     * German weekday names, spelled out here because the native image does not contain German locale data
     * and would fall back to abbreviated English names like "Wed".
     */
    private static final Map<DayOfWeek, String> GERMAN_WEEKDAYS = Map.of(
            DayOfWeek.MONDAY, "Montag",
            DayOfWeek.TUESDAY, "Dienstag",
            DayOfWeek.WEDNESDAY, "Mittwoch",
            DayOfWeek.THURSDAY, "Donnerstag",
            DayOfWeek.FRIDAY, "Freitag",
            DayOfWeek.SATURDAY, "Samstag",
            DayOfWeek.SUNDAY, "Sonntag");

    public EventDto toDto(Event apiEvent, String groupName) {

        String id = apiEvent.id();
        String name = apiEvent.title();
        String status = ""; //TBD
        ZonedDateTime beginsOn = apiEvent.beginsOn().withZoneSameInstant(ZoneId.of("Europe/Berlin"));
        String eventDate = beginsOn.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        String weekday = GERMAN_WEEKDAYS.get(beginsOn.getDayOfWeek());
        String dayMonth = beginsOn.format(DateTimeFormatter.ofPattern("dd.MM."));
        String time = beginsOn.format(DateTimeFormatter.ofPattern("HH:mm"));
        Address physicalAddress = apiEvent.physicalAddress();
        boolean venueKnown = physicalAddress != null;
        String venue = venueKnown ? physicalAddress.description() : "TBD";
        String address = venueKnown ? address(physicalAddress) : "";
        String link = apiEvent.url();
        String iCalLink = apiEvent.url() + "/export/ics";
        // Mobilizon descriptions can contain escaping backslashes which must not show up on the page
        String details = apiEvent.description() == null ? "" : apiEvent.description().replace("\\", "");
        String eventGroupName = groupName;
        boolean isPartnerEvent = false;

        String summary = Texts.plainText(details);

        return new EventDto(id, name, 0, 0, status, eventDate, weekday, dayMonth, time, venue, venueKnown, address,
                link, iCalLink, details, summary, eventGroupName, isPartnerEvent);
    }

    /**
     * Formats the address like "Straße 1, 55116 Mainz", leaving out the parts Mobilizon does not know.
     */
    private static String address(Address address) {
        String city = joinNonBlank(" ", address.postalCode(), address.locality());
        return joinNonBlank(", ", address.street(), city);
    }

    private static String joinNonBlank(String delimiter, String... parts) {
        return Stream.of(parts)
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(part -> !part.isEmpty())
                .collect(Collectors.joining(delimiter));
    }

}
