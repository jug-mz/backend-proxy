package de.jugmz.web;

import de.jugmz.meetup.EventDto;
import de.jugmz.meetup.EventService;
import de.jugmz.meetup.EventsUnavailableException;
import de.jugmz.partner.Partner;
import de.jugmz.partner.PartnerService;
import de.jugmz.sponsor.Sponsor;
import de.jugmz.sponsor.SponsorService;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.util.List;
import java.util.Optional;

/**
 * Renders the website on the server with Qute, so no JavaScript is needed in the browser.
 */
@Path("/")
@Produces(PageController.HTML)
@ApplicationScoped
public class PageController {

    static final String HTML = MediaType.TEXT_HTML + ";charset=UTF-8";
    private static final int RETRY_AFTER_SECONDS = 60;

    @CheckedTemplate
    static class Templates {
        static native TemplateInstance index(List<EventDto> upcoming,
                                             List<EventDto> past,
                                             List<Sponsor> sponsors,
                                             List<Partner> partners);

        static native TemplateInstance event(EventDto event,
                                             String pageUrl,
                                             List<Sponsor> sponsors,
                                             List<Partner> partners);

        static native TemplateInstance notFound(List<Sponsor> sponsors,
                                                List<Partner> partners);

        static native TemplateInstance unavailable(List<Sponsor> sponsors,
                                                   List<Partner> partners);
    }

    private final EventService eventService;
    private final SponsorService sponsorService;
    private final PartnerService partnerService;
    private final String baseUrl;

    @Inject
    public PageController(EventService eventService,
                          SponsorService sponsorService,
                          PartnerService partnerService,
                          @ConfigProperty(name = "site.base-url") String baseUrl) {
        this.eventService = eventService;
        this.sponsorService = sponsorService;
        this.partnerService = partnerService;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @GET
    public TemplateInstance index() {
        return Templates.index(eventService.upcoming(), eventService.past(), sponsors(), partners());
    }

    /**
     * The templates are rendered here, because the Qute integration would replace the content type (and with it the
     * charset) of a response whose entity is a TemplateInstance.
     */
    @GET
    @Path("/event/{id}")
    public Response event(@PathParam("id") String id) {
        Optional<EventDto> event;
        try {
            event = eventService.event(id);
        } catch (EventsUnavailableException e) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .header(HttpHeaders.RETRY_AFTER, RETRY_AFTER_SECONDS)
                    .entity(Templates.unavailable(sponsors(), partners()).render())
                    .type(HTML)
                    .build();
        }

        if (event.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Templates.notFound(sponsors(), partners()).render())
                    .type(HTML)
                    .build();
        }

        String pageUrl = baseUrl + "/event/" + event.get().id();
        return Response.ok(Templates.event(event.get(), pageUrl, sponsors(), partners()).render(), HTML).build();
    }

    /**
     * Keeps links to the former JavaScript detail page working.
     */
    @GET
    @Path("/event.html")
    public Response legacyEvent(@QueryParam("id") String id) {
        if (id == null || id.isBlank()) {
            return Response.status(Response.Status.MOVED_PERMANENTLY).location(URI.create("/")).build();
        }
        return Response.status(Response.Status.MOVED_PERMANENTLY)
                .location(UriBuilder.fromPath("/event/{id}").build(id))
                .build();
    }

    @GET
    @Path("/index.html")
    public Response legacyIndex() {
        return Response.status(Response.Status.MOVED_PERMANENTLY).location(URI.create("/")).build();
    }

    private List<Sponsor> sponsors() {
        return sponsorService.inRandomOrder();
    }

    private List<Partner> partners() {
        return partnerService.inRandomOrder();
    }
}
