package de.jugmz.web;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static de.jugmz.mobilizon.FakeMobilizonClient.UNKNOWN_UUID;
import static de.jugmz.mobilizon.FakeMobilizonClient.UPCOMING_ID;
import static de.jugmz.mobilizon.FakeMobilizonClient.UPCOMING_UUID;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.hamcrest.Matchers.startsWith;

@QuarkusTest
class PageControllerTest {

    private static final String HTML_UTF8 = "text/html;charset=UTF-8";

    @Test
    void indexRendersEventsOnTheServer() {
        given().when().get("/")
                .then()
                .statusCode(200)
                .contentType(HTML_UTF8)
                .body(not(containsString("<script")))
                .body(stringContainsInOrder(
                        "Kommende Events",
                        "Heutiges Event",
                        "Kommendes Event",
                        "Vergangene Events",
                        "Vergangenes Event"))
                .body(containsString("href=\"/event/" + UPCOMING_ID + "\""));
    }

    @Test
    void indexShowsDateVenueAndActionsOfUpcomingEvents() {
        given().when().get("/")
                .then()
                .statusCode(200)
                .body(containsString("<span class=\"event-time\">18:30 Uhr</span>"))
                .body(containsString("<p class=\"event-speakers\">Anna Beispiel und Ben Muster</p>"))
                .body(containsString("Zu Gast bei <strong>ilume informatik ag</strong>"))
                .body(containsString("<p class=\"event-address\">Straße 1, 55116 Mainz</p>"))
                .body(containsString("href=\"https://events.ijug.eu/events/" + UPCOMING_UUID + "/export/ics\""))
                .body(containsString("Auf Mobilizon anmelden"));
    }

    @Test
    void indexEscapesEventTitles() {
        given().when().get("/")
                .then()
                .statusCode(200)
                .body(containsString("Kommendes Event &lt;Java &amp; Co&gt;"))
                .body(not(containsString("<Java & Co>")));
    }

    @Test
    void indexShowsSponsorsAndPartners() {
        given().when().get("/")
                .then()
                .statusCode(200)
                .body(containsString("/img/sponsors/qaware.svg"))
                .body(containsString("/img/sponsors/ilume.svg"))
                .body(containsString("/img/sponsors/lambdaschmiede.svg"))
                .body(containsString("/img/partners/jax.jpg"))
                .body(containsString("/img/partners/javaland.png"));
    }

    @Test
    void eventPageHasMetadataForLinkPreviews() {
        given().when().get("/event/" + UPCOMING_ID)
                .then()
                .statusCode(200)
                .contentType(HTML_UTF8)
                .body(containsString("<title>Kommendes Event &lt;Java &amp; Co&gt; - JUG Mainz</title>"))
                .body(containsString("<meta property=\"og:title\" content=\"Kommendes Event &lt;Java &amp; Co&gt;\">"))
                .body(containsString("<meta property=\"og:site_name\" content=\"JUG Mainz\">"))
                .body(containsString("<meta property=\"og:image\" content=\"https://test.jug-mz.example/img/og-image.png\">"))
                .body(containsString("<meta name=\"twitter:card\" content=\"summary_large_image\">"))
                .body(containsString("<link rel=\"canonical\" href=\"https://test.jug-mz.example/event/" + UPCOMING_ID + "\">"))
                .body(containsString("<meta property=\"og:url\" content=\"https://test.jug-mz.example/event/" + UPCOMING_ID + "\">"))
                .body(not(containsString("<script")));
    }

    @Test
    void eventPageShowsSpeakers() {
        given().when().get("/event/" + UPCOMING_ID)
                .then()
                .statusCode(200)
                .body(containsString("<p class=\"event-speakers\">Anna Beispiel und Ben Muster</p>"));
    }

    @Test
    void eventPageShowsActionButtons() {
        given().when().get("/event/" + UPCOMING_ID)
                .then()
                .statusCode(200)
                .body(containsString("class=\"button button-primary\" href=\"https://events.ijug.eu/events/" + UPCOMING_UUID + "\""))
                .body(containsString("class=\"button button-secondary\" href=\"https://events.ijug.eu/events/" + UPCOMING_UUID + "/export/ics\""));
    }

    @Test
    void eventPageRendersDescriptionAsHtmlWithoutBackslashes() {
        given().when().get("/event/" + UPCOMING_ID)
                .then()
                .statusCode(200)
                .body(containsString("<h3>Über das Event</h3><p>Beschreibung mit Backslash</p>"))
                .body(not(containsString("\\")));
    }

    @Test
    void eventPageCanBeOpenedByUuidAndPointsToTheNumericId() {
        given().when().get("/event/" + UPCOMING_UUID)
                .then()
                .statusCode(200)
                .body(containsString("<meta property=\"og:url\" content=\"https://test.jug-mz.example/event/" + UPCOMING_ID + "\">"));
    }

    @Test
    void unknownEventIdIsNotFound() {
        given().when().get("/event/12345")
                .then()
                .statusCode(404)
                .contentType(HTML_UTF8)
                .body(containsString("Event nicht gefunden"));
    }

    @Test
    void unknownEventUuidIsNotFound() {
        given().when().get("/event/" + UNKNOWN_UUID)
                .then()
                .statusCode(404)
                .body(containsString("Event nicht gefunden"));
    }

    @Test
    void formerDetailPageRedirectsToTheNewUrl() {
        given().redirects().follow(false)
                .when().get("/event.html?id=" + UPCOMING_ID)
                .then()
                .statusCode(301)
                .header("Location", equalTo("https://test.jug-mz.example/event/" + UPCOMING_ID));
    }

    @Test
    void formerDetailPageWithoutIdRedirectsToTheIndex() {
        given().redirects().follow(false)
                .when().get("/event.html")
                .then()
                .statusCode(301)
                .header("Location", equalTo("https://test.jug-mz.example/"));
    }

    @Test
    void formerIndexPageRedirectsToTheRoot() {
        given().redirects().follow(false)
                .when().get("/index.html")
                .then()
                .statusCode(301)
                .header("Location", equalTo("https://test.jug-mz.example/"));
    }

    @Test
    void jsonApiIsGone() {
        given().when().get("/api/meetup/upcoming").then().statusCode(404);
        given().when().get("/api/meetup/past").then().statusCode(404);
        given().when().get("/api/meetup/" + UPCOMING_ID).then().statusCode(404);
        given().when().get("/api/sponsor").then().statusCode(404);
        given().when().get("/api/partner").then().statusCode(404);
    }

    @Test
    void staticResourcesAreStillServed() {
        given().when().get("/static/css/main-20200114.css")
                .then()
                .statusCode(200)
                .contentType(startsWith("text/css"));
    }

    @Test
    void indexHasMetadataForLinkPreviews() {
        given().when().get("/")
                .then()
                .statusCode(200)
                .body(containsString("<title>JUG Mainz</title>"))
                .body(containsString("<meta name=\"description\" content=\"Die JUG Mainz ist die Community"))
                .body(containsString("<meta property=\"og:title\" content=\"JUG Mainz\">"))
                .body(containsString("<meta property=\"og:description\" content=\"Die JUG Mainz ist die Community"))
                .body(containsString("<meta property=\"og:url\" content=\"https://test.jug-mz.example/\">"))
                .body(containsString("<meta property=\"og:image\" content=\"https://test.jug-mz.example/img/og-image.png\">"))
                .body(containsString("<meta name=\"twitter:card\" content=\"summary_large_image\">"))
                .body(containsString("<meta name=\"twitter:image\" content=\"https://test.jug-mz.example/img/og-image.png\">"));
    }

    @Test
    void eventDescriptionStartsWithDateVenueAndSpeakersAndSkipsHeadings() {
        given().when().get("/event/" + UPCOMING_ID)
                .then()
                .statusCode(200)
                .body(matchesPattern("(?s).*<meta property=\"og:description\" content=\""
                        + "\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2} Uhr, ilume informatik ag, mit Anna Beispiel und Ben Muster: "
                        + "Beschreibung mit Backslash\">.*"))
                .body(not(containsString("content=\"Über das Event")));
    }

    @Test
    void previewImageIsServed() {
        given().when().get("/img/og-image.png")
                .then()
                .statusCode(200)
                .contentType("image/png");
    }

    @Test
    void errorPagesHaveNoCanonicalUrl() {
        given().when().get("/event/12345")
                .then()
                .statusCode(404)
                .body(containsString("<title>Event nicht gefunden - JUG Mainz</title>"))
                .body(not(containsString("og:url")))
                .body(not(containsString("rel=\"canonical\"")));
    }
}
