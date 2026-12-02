package io.github.itech_mm.apiro.web.docs;

import java.util.List;

public record DocPage(String slug, String title, String html, List<Heading> headings, List<Section> sections) {

    public record Heading(String id, String text) {
    }

    public record Section(String heading, String anchor, String text) {
    }
}
