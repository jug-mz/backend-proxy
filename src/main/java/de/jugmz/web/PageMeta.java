package de.jugmz.web;

/**
 * Metadata of a page for search engines and link previews (Open Graph, X/Twitter cards).
 *
 * @param title       the HTML title of the page
 * @param headline    the title shown in link previews, which show the site name separately
 * @param description a plain text description, ideally 120 to 160 characters long
 * @param url         the canonical, absolute URL of the page, or null for error pages
 * @param image       the absolute URL of the preview image (1200 x 630 pixels)
 */
public record PageMeta(String title,
                       String headline,
                       String description,
                       String url,
                       String image) {
}
