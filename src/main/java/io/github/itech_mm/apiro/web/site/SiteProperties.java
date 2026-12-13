package io.github.itech_mm.apiro.web.site;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("apiro.web")
public record SiteProperties(
        String appVersion,
        String releaseUrl,
        String repositoryUrl,
        String issuesUrl,
        Downloads downloads,
        String sdkVersion,
        String sdkRepositoryUrl,
        String sdkArtifactUrl) {

    public record Downloads(
            String desktopWindowsUrl,
            String desktopMacosUrl,
            String desktopLinuxUrl,
            String cliWindowsUrl,
            String cliMacosUrl,
            String cliLinuxUrl) {
    }
}
