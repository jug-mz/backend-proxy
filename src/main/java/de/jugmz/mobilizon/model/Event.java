package de.jugmz.mobilizon.model;

import java.time.ZonedDateTime;

public record Event(String id,
                    String uuid,
                    String title,
                    String slug,
                    String description,
                    ZonedDateTime beginsOn,
                    Address physicalAddress,
                    String url) {
}
