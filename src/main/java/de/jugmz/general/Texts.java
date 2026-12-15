package de.jugmz.general;

import java.util.regex.Pattern;

/**
 * Helpers to turn HTML from Mobilizon into short plain texts, e.g. for link previews.
 */
public final class Texts {

    private static final Pattern HEADING = Pattern.compile("<h[1-6][^>]*>.*?</h[1-6]>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern TAG = Pattern.compile("<[^>]*>");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private Texts() {
    }

    /**
     * Removes all markup from an HTML snippet. Headings are left out, because Mobilizon descriptions often start
     * with generic ones like "Über diese Veranstaltung".
     */
    public static String plainText(String html) {
        if (html == null) {
            return "";
        }
        String text = HEADING.matcher(html).replaceAll(" ");
        text = TAG.matcher(text).replaceAll(" ");
        text = text.replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&amp;", "&");
        return WHITESPACE.matcher(text).replaceAll(" ").strip();
    }

    /**
     * Shortens a text to at most {@code maxLength} characters, cutting at a word boundary and adding an ellipsis.
     */
    public static String shorten(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        int cut = text.lastIndexOf(' ', maxLength - 1);
        return text.substring(0, cut > 0 ? cut : maxLength - 1).strip() + "…";
    }
}
