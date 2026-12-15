package de.jugmz.web;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static de.jugmz.mobilizon.FakeMobilizonClient.UPCOMING_ID;
import static de.jugmz.mobilizon.FakeMobilizonClient.UPCOMING_UUID;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

/**
 * The website must stay usable if Mobilizon cannot be reached and nothing has been cached yet.
 */
@QuarkusTest
@TestProfile(PageControllerMobilizonDownTest.MobilizonDown.class)
class PageControllerMobilizonDownTest {

    public static class MobilizonDown implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of("fake-mobilizon.available", "false");
        }
    }

    @Test
    void indexIsRenderedWithoutEvents() {
        given().when().get("/")
                .then()
                .statusCode(200)
                .contentType("text/html;charset=UTF-8")
                .body(containsString("Unser nächster Termin ist noch nicht angekündigt"))
                .body(containsString("Keine Events vorhanden"))
                .body(containsString("/img/sponsors/qaware.svg"));
    }

    @Test
    void eventPageIsUnavailable() {
        given().when().get("/event/" + UPCOMING_ID)
                .then()
                .statusCode(503)
                .contentType("text/html;charset=UTF-8")
                .header("Retry-After", "60")
                .body(containsString("Event gerade nicht verfügbar"));
    }

    @Test
    void eventPageByUuidIsUnavailable() {
        given().when().get("/event/" + UPCOMING_UUID)
                .then()
                .statusCode(503)
                .body(containsString("Event gerade nicht verfügbar"));
    }
}
