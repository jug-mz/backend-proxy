package de.jugmz.mobilizon.model;

/**
 * Additional information of an event. Fields added in the Mobilizon UI get a random key like "mz:plain:6cogyj",
 * so they can only be recognized by their title.
 */
public record EventMetadata(String key,
                            String title,
                            String type,
                            String value) {
}
