package de.jugmz.mobilizon;

import de.jugmz.general.Texts;
import de.jugmz.meetup.EventDto;
import de.jugmz.mobilizon.model.Address;
import de.jugmz.mobilizon.model.Event;
import de.jugmz.mobilizon.model.EventMetadata;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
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

    /**
     * Titles of the metadata fields holding a speaker, e.g. "Speaker", "Speakerin" or "Sprecher:innen".
     * The title is typed by hand in the Mobilizon UI, so case and surrounding whitespace are ignored.
     */
    private static final Pattern SPEAKER_TITLE =
            Pattern.compile("(speaker|sprecher)(s|in|innen|[:*_]innen)?", Pattern.CASE_INSENSITIVE);

    public EventDto toDto(Event apiEvent, String groupName) {

        String id = apiEvent.id();
        String name = apiEvent.title();
        String speakers = speakers(apiEvent.metadata());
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

        return new EventDto(id, name, speakers, 0, 0, status, eventDate, weekday, dayMonth, time, venue, venueKnown, address,
                link, iCalLink, details, summary, eventGroupName, isPartnerEvent);
    }

    /**
     * Collects the speakers from all speaker fields. A field can also hold several names separated by commas.
     */
    private static String speakers(List<EventMetadata> metadata) {
        if (metadata == null) {
            return "";
        }
        List<String> names = metadata.stream()
                .filter(field -> field.title() != null && SPEAKER_TITLE.matcher(field.title().strip()).matches())
                .map(EventMetadata::value)
                .filter(Objects::nonNull)
                .flatMap(value -> Stream.of(value.split(",")))
                .map(String::strip)
                .filter(speaker -> !speaker.isEmpty())
                .distinct()
                .toList();
        if (names.size() < 2) {
            return String.join("", names);
        }
        return String.join(", ", names.subList(0, names.size() - 1)) + " und " + names.getLast();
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
