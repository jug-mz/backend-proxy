package de.jugmz.mobilizon.model;

import java.time.ZonedDateTime;
import java.util.List;

public record Event(String id,
                    String uuid,
                    String title,
                    String slug,
                    String description,
                    ZonedDateTime beginsOn,
                    Address physicalAddress,
                    String url,
                    List<EventMetadata> metadata) {
}
