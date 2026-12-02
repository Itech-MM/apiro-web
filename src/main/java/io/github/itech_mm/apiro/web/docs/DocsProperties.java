package io.github.itech_mm.apiro.web.docs;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("apiro.web.docs")
public record DocsProperties(List<String> pages) {

    public DocsProperties {
        pages = pages == null ? List.of() : List.copyOf(pages);
    }
}
