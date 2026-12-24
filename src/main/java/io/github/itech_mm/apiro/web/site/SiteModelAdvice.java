package io.github.itech_mm.apiro.web.site;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@ControllerAdvice
public class SiteModelAdvice {

    private final SiteProperties site;

    public SiteModelAdvice(SiteProperties site) {
        this.site = site;
    }

    @ModelAttribute("site")
    public SiteProperties site() {
        return site;
    }

    @ModelAttribute("canonicalUrl")
    public String canonicalUrl(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        return ServletUriComponentsBuilder.fromRequestUri(request).replaceQuery(null).build().toUriString();
    }

    @ModelAttribute("ogImageUrl")
    public String ogImageUrl(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        return SeoController.baseUrl(request) + "/images/desktop/home-main-window.png";
    }

    @ModelAttribute("appJsonLd")
    public String appJsonLd(HttpServletRequest request) {
        if (request == null || site == null) {
            return "";
        }
        String base = SeoController.baseUrl(request);
        String version = site.appVersion() == null ? "1.1.0" : site.appVersion();
        String repo = site.repositoryUrl() == null ? "" : site.repositoryUrl();
        String image = base + "/images/desktop/home-main-window.png";
        return "{"
                + "\"@context\":\"https://schema.org\","
                + "\"@type\":\"SoftwareApplication\","
                + "\"name\":\"Apiro\","
                + "\"applicationCategory\":\"DeveloperApplication\","
                + "\"operatingSystem\":\"Windows, macOS, Linux\","
                + "\"softwareVersion\":\"" + escapeJson(version) + "\","
                + "\"url\":\"" + escapeJson(base + "/") + "\","
                + "\"downloadUrl\":\"" + escapeJson(base + "/#download") + "\","
                + "\"image\":\"" + escapeJson(image) + "\","
                + "\"codeRepository\":\"" + escapeJson(repo) + "\","
                + "\"description\":\"Apiro is a tool for developers to send API requests, mock responses, and run multi-step scenarios from a desktop app or the command line.\","
                + "\"offers\":{\"@type\":\"Offer\",\"price\":\"0\",\"priceCurrency\":\"USD\"}"
                + "}";
    }

    private static String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("</", "<\\/");
    }
}
