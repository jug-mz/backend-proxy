package de.jugmz.mobilizon.fallback;

import de.jugmz.meetup.EventDto;
import de.jugmz.mobilizon.MobilizonMapper;
import de.jugmz.mobilizon.MobilizonService;
import de.jugmz.mobilizon.model.Event;
import org.eclipse.microprofile.faulttolerance.ExecutionContext;
import org.eclipse.microprofile.faulttolerance.FallbackHandler;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MobilizonEventByIdFallbackHandler implements FallbackHandler<Response> {

    Logger LOGGER = Logger.getLogger(MobilizonEventByIdFallbackHandler.class.getName());

    private final MobilizonService mobilizonService;
    private final MobilizonMapper mobilizonMapper;

    @Inject
    public MobilizonEventByIdFallbackHandler(MobilizonService mobilizonService, MobilizonMapper mobilizonMapper) {
        this.mobilizonService = mobilizonService;
        this.mobilizonMapper = mobilizonMapper;
    }

    @Override
    public Response handle(ExecutionContext executionContext) {
        LOGGER.log(Level.INFO, "Serving 'Event By Id' Request from Fallback Handler");

        // Get event ID from method parameters
        Object[] parameters = executionContext.getParameters();
        if (parameters.length > 0 && parameters[0] instanceof String) {
            String eventId = (String) parameters[0];
            Optional<Event> event = mobilizonService.getEventByIdFromCache(eventId);

            if (event.isPresent()) {
                EventDto eventDto = mobilizonMapper.toDto(event.get(), "JUG Mainz");
                return Response.ok(eventDto).build();
            }
        }

        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
