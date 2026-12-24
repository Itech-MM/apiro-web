package io.github.itech_mm.apiro.web.site;

import io.github.itech_mm.apiro.web.docs.DocPage;
import io.github.itech_mm.apiro.web.docs.DocsCatalog;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
public class SeoController {

    private final DocsCatalog catalog;

    public SeoController(DocsCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robots(HttpServletRequest request) {
        String base = baseUrl(request);
        return "User-agent: *\n"
                + "Allow: /\n"
                + "Disallow: /docs/search\n"
                + "Sitemap: " + base + "/sitemap.xml\n";
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap(HttpServletRequest request) {
        String base = baseUrl(request);
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        appendUrl(xml, base + "/", "1.0", "weekly");
        appendUrl(xml, base + "/plugins", "0.8", "weekly");
        for (DocPage page : catalog.pages()) {
            appendUrl(xml, base + "/docs/" + escapeXml(page.slug()), "0.9", "weekly");
        }
        xml.append("</urlset>\n");
        return xml.toString();
    }

    static String baseUrl(HttpServletRequest request) {
        String url = ServletUriComponentsBuilder.fromContextPath(request).build().toUriString();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private static void appendUrl(StringBuilder xml, String loc, String priority, String freq) {
        xml.append("  <url>\n");
        xml.append("    <loc>").append(escapeXml(loc)).append("</loc>\n");
        xml.append("    <changefreq>").append(freq).append("</changefreq>\n");
        xml.append("    <priority>").append(priority).append("</priority>\n");
        xml.append("  </url>\n");
    }

    private static String escapeXml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
