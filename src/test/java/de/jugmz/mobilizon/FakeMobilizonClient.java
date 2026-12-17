package de.jugmz.mobilizon;

import de.jugmz.mobilizon.model.Address;
import de.jugmz.mobilizon.model.Event;
import de.jugmz.mobilizon.model.EventMetadata;
import de.jugmz.mobilizon.model.Group;
import de.jugmz.mobilizon.model.OrganizedEvent;
import io.quarkus.test.Mock;
import org.eclipse.microprofile.config.ConfigProvider;

import java.net.ConnectException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Replaces the GraphQL client in tests, so they do not depend on events.ijug.eu.
 * <p>
 * With the config property {@code fake-mobilizon.available=false} every call fails like an unreachable server.
 */
@Mock
public class FakeMobilizonClient implements MobilizonClient {

    public static final String PAST_ID = "1";
    public static final String TODAY_ID = "2";
    public static final String UPCOMING_ID = "3";
    public static final String UPCOMING_UUID = "33333333-3333-3333-3333-333333333333";
    public static final String UNKNOWN_UUID = "99999999-9999-9999-9999-999999999999";

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    @Override
    public Group group(String preferredUsername, int limit) {
        failIfUnavailable();
        LocalDate today = LocalDate.now(BERLIN);
        List<Event> events = List.of(
                event(PAST_ID, "11111111-1111-1111-1111-111111111111", "Vergangenes Event",
                        today.minusDays(1).atTime(19, 0).atZone(BERLIN)),
                // Starts right after midnight, so it has already started for most of the day
                event(TODAY_ID, "22222222-2222-2222-2222-222222222222", "Heutiges Event",
                        today.atTime(LocalTime.of(0, 5)).atZone(BERLIN)),
                event(UPCOMING_ID, UPCOMING_UUID, "Kommendes Event <Java & Co>",
                        today.plusMonths(1).atTime(18, 30).atZone(BERLIN)));
        return new Group("JUG Mainz", new OrganizedEvent(events.size(), events));
    }

    private static Event event(String id, String uuid, String title, ZonedDateTime beginsOn) {
        return new Event(id, uuid, title, "event-" + id,
                "<h3>Über das Event</h3><p>Beschreibung mit \\\\Backslash\\\\</p>",
                beginsOn.withZoneSameInstant(ZoneId.of("UTC")),
                new Address("ilume informatik ag", "Straße 1", "55116", "Mainz"),
                "https://events.ijug.eu/events/" + uuid,
                List.of(new EventMetadata("mz:plain:abc12", "Speaker", "STRING", "Anna Beispiel"),
                        new EventMetadata("mz:plain:def34", "Speaker", "STRING", "Ben Muster"),
                        new EventMetadata("mz:live", "Livestream", "BOOLEAN", "true")));
    }

    private static void failIfUnavailable() {
        boolean available = ConfigProvider.getConfig()
                .getOptionalValue("fake-mobilizon.available", Boolean.class)
                .orElse(true);
        if (!available) {
            throw new IllegalStateException("Mobilizon is down", new ConnectException("Connection refused"));
        }
    }
}
