package de.jugmz.mobilizon;

import de.jugmz.meetup.EventDto;
import de.jugmz.mobilizon.model.Address;
import de.jugmz.mobilizon.model.Event;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MobilizonMapperTest {

    private final MobilizonMapper mapper = new MobilizonMapper();

    @Test
    void formatsDateInGermanAndBerlinTime() {
        // 17:30 UTC is 18:30 in Berlin, a Wednesday
        EventDto dto = mapper.toDto(event("2027-01-27T17:30:00Z"), "JUG Mainz");

        assertEquals("Mittwoch", dto.weekday());
        assertEquals("27.01.", dto.dayMonth());
        assertEquals("18:30", dto.time());
    }

    @Test
    void namesEveryWeekdayInGerman() {
        String[] expected = {"Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag"};
        for (int i = 0; i < expected.length; i++) {
            // 2027-01-25 is a Monday
            EventDto dto = mapper.toDto(event("2027-01-%02dT17:30:00Z".formatted(25 + i)), "JUG Mainz");
            assertEquals(expected[i], dto.weekday());
        }
    }

    private static Event event(String beginsOn) {
        return new Event("1", "uuid", "Titel", "slug", "", ZonedDateTime.parse(beginsOn),
                new Address("ilume informatik ag", "Straße 1", "55116", "Mainz"), "https://example.org/e");
    }
}
