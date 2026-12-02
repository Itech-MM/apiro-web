package io.github.itech_mm.apiro.web.site;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("apiro.web")
public record SiteProperties(String sdkVersion, String sdkRepositoryUrl, String sdkArtifactUrl) {
}
