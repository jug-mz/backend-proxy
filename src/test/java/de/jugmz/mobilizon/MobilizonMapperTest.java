package de.jugmz.mobilizon;

import de.jugmz.meetup.EventDto;
import de.jugmz.mobilizon.model.Address;
import de.jugmz.mobilizon.model.Event;
import de.jugmz.mobilizon.model.EventMetadata;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.List;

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

    @Test
    void hasNoSpeakersWithoutSpeakerFields() {
        assertEquals("", speakers());
        assertEquals("", mapper.toDto(event("2027-01-27T17:30:00Z", null), "JUG Mainz").speakers());
        assertEquals("", speakers(field("Livestream", "https://example.org/live")));
    }

    @Test
    void joinsSpeakersFromSeveralFields() {
        assertEquals("Anna Beispiel", speakers(field("Speaker", "Anna Beispiel")));
        assertEquals("Anna Beispiel und Ben Muster",
                speakers(field("Speaker", "Anna Beispiel"), field("Speaker", "Ben Muster")));
    }

    @Test
    void splitsCommaSeparatedSpeakers() {
        assertEquals("Anna Beispiel, Ben Muster und Carla Test",
                speakers(field("Speaker", "Anna Beispiel, Ben Muster"), field("Speaker", " Carla Test ")));
    }

    @Test
    void recognizesVariantsOfTheSpeakerTitle() {
        for (String title : List.of(" speaker ", "Speakerin", "Speakers", "Speaker:innen", "Sprecher", "Sprecher:innen")) {
            assertEquals("Anna Beispiel", speakers(field(title, "Anna Beispiel")), title);
        }
        assertEquals("", speakers(field("Speaker-Bio", "Anna Beispiel")));
    }

    private String speakers(EventMetadata... metadata) {
        return mapper.toDto(event("2027-01-27T17:30:00Z", List.of(metadata)), "JUG Mainz").speakers();
    }

    private static EventMetadata field(String title, String value) {
        return new EventMetadata("mz:plain:" + title.hashCode(), title, "STRING", value);
    }

    private static Event event(String beginsOn) {
        return event(beginsOn, List.of());
    }

    private static Event event(String beginsOn, List<EventMetadata> metadata) {
        return new Event("1", "uuid", "Titel", "slug", "", ZonedDateTime.parse(beginsOn),
                new Address("ilume informatik ag", "Straße 1", "55116", "Mainz"), "https://example.org/e", metadata);
    }
}
