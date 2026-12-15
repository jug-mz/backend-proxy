package de.jugmz.mobilizon;

import de.jugmz.SimplestCache;
import de.jugmz.mobilizon.model.Event;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MobilizonService {

    private final static String MEETUP_STATUS_UPCOMING = "upcoming";
    private final static String MEETUP_STATUS_PAST = "past";
    private final static int CACHE_DURATION_IN_SECONDS = 600;
    private final static int EVENT_LIMIT = 500;
    private final static ZoneId EVENT_ZONE = ZoneId.of("Europe/Berlin");
    private static final Logger log = LoggerFactory.getLogger(MobilizonService.class);

    private final MobilizonClient client;

    private SimplestCache<List<Event>> upcomingCache;
    private SimplestCache<List<Event>> pastCache;

    @Inject
    public MobilizonService(MobilizonClient mobilizonClient,
                            @ConfigProperty(name = "service.meetup.homeId") String homeId) {
        this.client = mobilizonClient;
        this.upcomingCache = new SimplestCache<>(CACHE_DURATION_IN_SECONDS, () -> this.requestAllUpcomingEvents(homeId));
        this.pastCache = new SimplestCache<>(CACHE_DURATION_IN_SECONDS, () -> this.requestAllPastEvents(homeId));
    }

    public List<Event> getUpcoming() {
        return upcomingCache.loadOrGet();
    }

    public List<Event> getUpcomingFromCache() {
        List<Event> cachedEvents = upcomingCache.getCached();
        return (cachedEvents == null) ? new ArrayList<>() : cachedEvents;
    }

    public List<Event> getPast() {
        return pastCache.loadOrGet();
    }

    public List<Event> getPastFromCache() {
        List<Event> cachedEvents = pastCache.getCached();
        return (cachedEvents == null) ? new ArrayList<>() : cachedEvents;
    }

    /**
     * Looks up an event of the group by its numeric Mobilizon id or its UUID.
     *
     * @return the event, or empty if the group has no such event
     * @throws RuntimeException if Mobilizon cannot be reached and the event is not cached
     */
    public Optional<Event> getEventById(String eventId) {
        try {
            return findIn(getUpcoming(), eventId).or(() -> findIn(getPast(), eventId));
        } catch (RuntimeException e) {
            Optional<Event> cached = getEventByIdFromCache(eventId);
            if (cached.isPresent()) {
                return cached;
            }
            throw e;
        }
    }

    public Optional<Event> getEventByIdFromCache(String eventId) {
        return findIn(upcomingCache.getCached(), eventId).or(() -> findIn(pastCache.getCached(), eventId));
    }

    private static Optional<Event> findIn(List<Event> events, String eventId) {
        if (events == null || eventId == null) {
            return Optional.empty();
        }
        return events.stream()
                .filter(event -> eventId.equals(event.id()) || eventId.equals(event.uuid()))
                .findFirst();
    }

    private List<Event> requestAllUpcomingEvents(String homeId) {
        try {
            LocalDate today = LocalDate.now(EVENT_ZONE);
            return client.group(homeId, EVENT_LIMIT).organizedEvents().elements()
                    .stream()
                    .filter(event -> !eventDay(event).isBefore(today))
                    .sorted(Comparator.comparing(Event::beginsOn))
                    .toList();
        } catch (Exception e) {
            log.error("Upsi", e);
            throw e;
        }
    }

    private List<Event> requestAllPastEvents(String homeId) {

        try {
            LocalDate today = LocalDate.now(EVENT_ZONE);
            return client.group(homeId, EVENT_LIMIT).organizedEvents().elements()
                    .stream()
                    .filter(event -> eventDay(event).isBefore(today))
                    .sorted(Comparator.comparing(Event::beginsOn).reversed())
                    .toList();
        } catch (Exception e) {
            log.error("Upsi", e);
            throw e;
        }

    }

    /**
     * The calendar day an event takes place on, in the local time of the JUG.
     */
    private static LocalDate eventDay(Event event) {
        return event.beginsOn().withZoneSameInstant(EVENT_ZONE).toLocalDate();
    }

}
