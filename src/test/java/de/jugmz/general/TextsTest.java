package de.jugmz.general;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextsTest {

    @Test
    void plainTextRemovesMarkupAndHeadings() {
        String html = "<h3>Über diese Veranstaltung</h3><p>Erster&nbsp;Absatz.</p>\n<p>Zweiter <strong>Absatz</strong> &amp; mehr.</p>";
        assertEquals("Erster Absatz. Zweiter Absatz & mehr.", Texts.plainText(html));
    }

    @Test
    void plainTextOfNothingIsEmpty() {
        assertEquals("", Texts.plainText(null));
    }

    @Test
    void shortenKeepsShortTexts() {
        assertEquals("Kurzer Text", Texts.shorten("Kurzer Text", 20));
    }

    @Test
    void shortenCutsAtAWordBoundary() {
        assertEquals("Ein etwas längerer…", Texts.shorten("Ein etwas längerer Text", 20));
    }

    @Test
    void shortenNeverExceedsTheMaximumLength() {
        String shortened = Texts.shorten("Einwortohneleerzeichendasvielzulangist", 10);
        assertEquals(10, shortened.length());
    }
}
