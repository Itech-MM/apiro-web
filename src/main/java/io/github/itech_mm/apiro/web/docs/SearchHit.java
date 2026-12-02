package io.github.itech_mm.apiro.web.docs;

public record SearchHit(String slug, String pageTitle, String heading, String anchor, String snippet) {

    public String label() {
        return heading.isEmpty() || heading.equals(pageTitle) ? pageTitle : pageTitle + " / " + heading;
    }

    public String fragment() {
        return anchor.isEmpty() ? "" : "#" + anchor;
    }
}
