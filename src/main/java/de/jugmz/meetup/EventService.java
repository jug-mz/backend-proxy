package de.jugmz.meetup;

import de.jugmz.mobilizon.MobilizonMapper;
import de.jugmz.mobilizon.MobilizonService;
import de.jugmz.mobilizon.model.Event;
import io.micrometer.core.annotation.Counted;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.SocketException;
import java.util.List;
import java.util.Optional;

/**
 * Provides the events of the JUG for the website. Protects the calls to Mobilizon with a timeout and retries and
 * falls back to the last successfully loaded events if Mobilizon cannot be reached.
 */
@ApplicationScoped
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);
    private static final String GROUP_NAME = "JUG Mainz";

    private final MobilizonService mobilizonService;
    private final MobilizonMapper mobilizonMapper;

    @Inject
    public EventService(MobilizonService mobilizonService, MobilizonMapper mobilizonMapper) {
        this.mobilizonService = mobilizonService;
        this.mobilizonMapper = mobilizonMapper;
    }

    @Counted("serviceCallsUpcoming")
    @Timeout(1000L)
    @Retry(abortOn = SocketException.class)
    @Fallback(fallbackMethod = "upcomingFromCache")
    public List<EventDto> upcoming() {
        return toDtos(mobilizonService.getUpcoming());
    }

    @Counted("serviceCallsPast")
    @Timeout(1000L)
    @Retry(abortOn = SocketException.class)
    @Fallback(fallbackMethod = "pastFromCache")
    public List<EventDto> past() {
        return toDtos(mobilizonService.getPast());
    }

    /**
     * @param eventId the numeric Mobilizon id or the UUID of the event
     * @return the event, or empty if it does not exist
     * @throws EventsUnavailableException if Mobilizon cannot be reached and the event is not cached
     */
    @Counted("serviceCallsEventById")
    @Timeout(1000L)
    @Retry(abortOn = SocketException.class)
    @Fallback(fallbackMethod = "eventFromCache")
    public Optional<EventDto> event(String eventId) {
        return mobilizonService.getEventById(eventId).map(this::toDto);
    }

    List<EventDto> upcomingFromCache() {
        log.info("Serving upcoming events from cache");
        return toDtos(mobilizonService.getUpcomingFromCache());
    }

    List<EventDto> pastFromCache() {
        log.info("Serving past events from cache");
        return toDtos(mobilizonService.getPastFromCache());
    }

    Optional<EventDto> eventFromCache(String eventId) {
        log.info("Serving event '{}' from cache", eventId);
        return Optional.of(mobilizonService.getEventByIdFromCache(eventId)
                .map(this::toDto)
                .orElseThrow(() -> new EventsUnavailableException(eventId)));
    }

    private List<EventDto> toDtos(List<Event> events) {
        return events.stream().map(this::toDto).toList();
    }

    private EventDto toDto(Event event) {
        return mobilizonMapper.toDto(event, GROUP_NAME);
    }
}
