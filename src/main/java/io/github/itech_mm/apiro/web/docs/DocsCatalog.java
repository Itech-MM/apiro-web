package io.github.itech_mm.apiro.web.docs;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import io.github.itech_mm.apiro.web.site.SiteProperties;
import java.util.regex.Pattern;
import jakarta.servlet.ServletContext;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Code;
import org.commonmark.node.Heading;
import org.commonmark.node.Image;
import org.commonmark.node.Link;
import org.commonmark.node.Node;
import org.commonmark.node.SoftLineBreak;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.commonmark.renderer.text.TextContentRenderer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class DocsCatalog {

    private static final Pattern COMMENT = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
    private static final Pattern LOCAL_LINK = Pattern.compile("^(apiro-[a-z]+)\\.md(#.*)?$");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");
    private static final Pattern SLUG_REMOVED = Pattern.compile("[^\\p{L}\\p{N} _-]");
    private static final Pattern IMAGE_TEXT = Pattern.compile("\"([^\"]*)\" \\(/images/[^)]*\\)");
    private static final Pattern PLACEHOLDER_PARAGRAPH = Pattern.compile(
            "<p>\\s*(<img\\b[^>]*data-shot-placeholder=\"([^\"]+)\"[^>]*>)\\s*</p>");
    private static final Pattern PLACEHOLDER_IMG = Pattern.compile(
            "<img\\b[^>]*data-shot-placeholder=\"([^\"]+)\"[^>]*>");
    private static final Pattern ALT_ATTR = Pattern.compile("\\balt=\"([^\"]*)\"");
    private static final int MAX_TERMS = 8;
    private static final int MAX_HITS = 30;

    private final List<DocPage> pages;

    public DocsCatalog(DocsProperties properties) {
        this(properties, "", null);
    }

    public DocsCatalog(DocsProperties properties, String contextPath) {
        this(properties, contextPath, null);
    }

    public DocsCatalog(DocsProperties properties, String contextPath, SiteProperties siteProperties) {
        String normalizedContextPath = normalizeContextPath(contextPath);
        List<Extension> extensions = List.of(TablesExtension.create());
        Parser parser = Parser.builder().extensions(extensions).build();
        TextContentRenderer text = TextContentRenderer.builder().extensions(extensions).build();
        this.pages = properties.pages().stream()
                .map(name -> load(name, parser, text, extensions, normalizedContextPath, siteProperties))
                .toList();
    }

    @Autowired
    public DocsCatalog(DocsProperties properties,
            ObjectProvider<ServletContext> servletContextProvider,
            @Value("${server.servlet.context-path:}") String configuredContextPath,
            ObjectProvider<SiteProperties> sitePropertiesProvider) {
        this(properties,
                resolveContextPath(servletContextProvider.getIfAvailable(), configuredContextPath),
                sitePropertiesProvider.getIfAvailable());
    }

    private static String resolveContextPath(ServletContext servletContext, String configuredContextPath) {
        if (servletContext != null) {
            String runtimePath = normalizeContextPath(servletContext.getContextPath());
            if (!runtimePath.isEmpty()) {
                return runtimePath;
            }
            if (!"MockServletContext".equals(servletContext.getClass().getSimpleName())) {
                return "";
            }
        }
        return configuredContextPath;
    }

    public List<DocPage> pages() {
        return pages;
    }

    public Optional<DocPage> find(String slug) {
        return pages.stream().filter(page -> page.slug().equals(slug)).findFirst();
    }

    public List<SearchHit> search(String query) {
        List<String> terms = Arrays.stream(query.toLowerCase(Locale.ROOT).split("\\s+"))
                .filter(term -> !term.isEmpty())
                .distinct()
                .limit(MAX_TERMS)
                .toList();
        if (terms.isEmpty()) {
            return List.of();
        }
        record Scored(int score, SearchHit hit) {
        }
        List<Scored> scored = new ArrayList<>();
        for (DocPage page : pages) {
            for (DocPage.Section section : page.sections()) {
                String heading = section.heading().toLowerCase(Locale.ROOT);
                String body = section.text().toLowerCase(Locale.ROOT);
                int score = 0;
                boolean matchedAll = true;
                for (String term : terms) {
                    int headingHits = occurrences(heading, term);
                    int bodyHits = occurrences(body, term);
                    if (headingHits == 0 && bodyHits == 0) {
                        matchedAll = false;
                        break;
                    }
                    score += headingHits * 10 + Math.min(bodyHits, 5);
                }
                if (matchedAll) {
                    scored.add(new Scored(score, new SearchHit(page.slug(), page.title(), section.heading(),
                            section.anchor(), snippet(section.text(), body, terms))));
                }
            }
        }
        return scored.stream()
                .sorted(Comparator.comparingInt(Scored::score).reversed())
                .limit(MAX_HITS)
                .map(Scored::hit)
                .toList();
    }

    private static int occurrences(String body, String term) {
        int count = 0;
        for (int at = body.indexOf(term); at >= 0; at = body.indexOf(term, at + term.length())) {
            count++;
        }
        return count;
    }

    private static String snippet(String text, String lowerText, List<String> terms) {
        int first = -1;
        for (String term : terms) {
            int at = lowerText.indexOf(term);
            if (at >= 0 && (first < 0 || at < first)) {
                first = at;
            }
        }
        int start = Math.min(Math.max(0, first - 60), text.length());
        int end = Math.min(text.length(), start + 200);
        return (start > 0 ? "…" : "") + text.substring(start, end) + (end < text.length() ? "…" : "");
    }

    private static DocPage load(String name, Parser parser, TextContentRenderer text, List<Extension> extensions,
            String contextPath, SiteProperties siteProperties) {
        String raw;
        try {
            raw = new ClassPathResource("docs/" + name + ".md").getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Missing documentation file docs/" + name + ".md", e);
        }
        String markdown = applySitePlaceholders(COMMENT.matcher(raw).replaceAll(""), siteProperties);
        Node document = parser.parse(markdown);

        Map<Node, String> ids = new IdentityHashMap<>();
        Map<String, Integer> used = new HashMap<>();
        List<DocPage.Heading> headings = new ArrayList<>();
        List<DocPage.Section> sections = new ArrayList<>();
        String title = null;
        String currentHeading = "";
        String currentAnchor = "";
        StringBuilder currentText = new StringBuilder();
        for (Node node = document.getFirstChild(); node != null; node = node.getNext()) {
            if (node instanceof Heading heading) {
                String headingText = plain(heading);
                String id = uniqueId(headingText, used);
                ids.put(heading, id);
                addSection(sections, currentHeading, currentAnchor, currentText);
                currentText = new StringBuilder();
                if (heading.getLevel() == 1) {
                    if (title == null) {
                        title = headingText;
                    }
                    currentHeading = headingText;
                    currentAnchor = "";
                } else {
                    currentHeading = headingText;
                    currentAnchor = id;
                    if (heading.getLevel() == 2) {
                        headings.add(new DocPage.Heading(id, headingText));
                    }
                }
            } else {
                currentText.append(' ').append(IMAGE_TEXT.matcher(text.render(node)).replaceAll("$1"));
            }
        }
        addSection(sections, currentHeading, currentAnchor, currentText);

        HtmlRenderer renderer = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(true)
                .sanitizeUrls(true)
                .attributeProviderFactory(context -> (node, tag, attributes) -> {
                    if (node instanceof Heading) {
                        String id = ids.get(node);
                        if (id != null) {
                            attributes.put("id", id);
                        }
                    } else if (node instanceof Image) {
                        decorate(attributes, contextPath);
                    } else if (node instanceof Link) {
                        decorateLink(attributes, contextPath);
                    }
                })
                .build();

        String rendered = replaceMissingImagePlaceholders(renderer.render(document));
        return new DocPage(slug(name), title == null ? name : title, rendered,
                List.copyOf(headings), List.copyOf(sections));
    }

    private static void decorateLink(Map<String, String> attributes, String contextPath) {
        String href = attributes.get("href");
        if (href == null || href.isBlank()) {
            return;
        }
        Matcher matcher = LOCAL_LINK.matcher(href);
        if (matcher.matches()) {
            attributes.put("href", withContextPath(contextPath, "/docs/" + slug(matcher.group(1))
                    + (matcher.group(2) == null ? "" : matcher.group(2))));
            return;
        }
        if (href.startsWith("/") && !href.startsWith("//")) {
            attributes.put("href", withContextPath(contextPath, href));
            return;
        }
        String lower = href.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            if (isDownloadHref(lower)) {
                attributes.put("download", "");
            } else {
                attributes.put("target", "_blank");
                attributes.put("rel", "noopener noreferrer");
            }
        }
    }

    private static boolean isDownloadHref(String lowerHref) {
        return lowerHref.contains("/releases/download/")
                || lowerHref.endsWith(".deb")
                || lowerHref.endsWith(".rpm")
                || lowerHref.endsWith(".dmg")
                || lowerHref.endsWith(".pkg")
                || lowerHref.endsWith(".msi")
                || lowerHref.endsWith(".exe")
                || lowerHref.endsWith(".tar.gz")
                || lowerHref.endsWith(".zip");
    }

    private static void decorate(Map<String, String> attributes, String contextPath) {
        attributes.put("loading", "lazy");
        attributes.put("decoding", "async");
        String src = attributes.get("src");
        if (src == null || src.contains("..")) {
            return;
        }
        if (!src.startsWith("/images/")) {
            if (src.startsWith("/") && !src.startsWith("//")) {
                attributes.put("src", withContextPath(contextPath, src));
            }
            return;
        }
        ClassPathResource resource = new ClassPathResource("static" + src);
        if (!resource.exists()) {
            attributes.put("data-shot-placeholder", src);
            return;
        }
        try {
            byte[] bytes = resource.getContentAsByteArray();
            try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
                Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
                if (readers.hasNext()) {
                    ImageReader reader = readers.next();
                    try {
                        reader.setInput(stream);
                        attributes.put("width", String.valueOf(reader.getWidth(0)));
                        attributes.put("height", String.valueOf(reader.getHeight(0)));
                    } finally {
                        reader.dispose();
                    }
                }
            }
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            attributes.put("src", withContextPath(contextPath, src + "?v=" + HexFormat.of().formatHex(digest, 0, 5)));
        } catch (IOException | NoSuchAlgorithmException e) {
            attributes.put("src", withContextPath(contextPath, src));
        }
    }

    private static String applySitePlaceholders(String markdown, SiteProperties site) {
        String appVersion = site != null && hasText(site.appVersion()) ? site.appVersion().trim() : "1.0.1";
        String releaseUrl = site != null && hasText(site.releaseUrl())
                ? site.releaseUrl().trim()
                : "https://github.com/flexitech-mm/apiro/releases/tag/v" + appVersion;
        String sdkVersion = site != null && hasText(site.sdkVersion()) ? site.sdkVersion().trim() : "1.0.1";
        SiteProperties.Downloads downloads = site != null ? site.downloads() : null;
        String desktopWin = downloads != null && hasText(downloads.desktopWindowsUrl())
                ? downloads.desktopWindowsUrl().trim()
                : "https://github.com/flexitech-mm/apiro/releases/download/v" + appVersion + "/Apiro-" + appVersion + "-windows-x64.msi";
        String desktopMac = downloads != null && hasText(downloads.desktopMacosUrl())
                ? downloads.desktopMacosUrl().trim()
                : "https://github.com/flexitech-mm/apiro/releases/download/v" + appVersion + "/Apiro-" + appVersion + "-macos-arm64.dmg";
        String desktopLinux = downloads != null && hasText(downloads.desktopLinuxUrl())
                ? downloads.desktopLinuxUrl().trim()
                : "https://github.com/flexitech-mm/apiro/releases/download/v" + appVersion + "/Apiro-" + appVersion + "-linux-amd64.deb";
        String cliWin = downloads != null && hasText(downloads.cliWindowsUrl())
                ? downloads.cliWindowsUrl().trim()
                : "https://github.com/flexitech-mm/apiro/releases/download/v" + appVersion + "/apiro-cli-" + appVersion + "-windows-x64.zip";
        String cliMac = downloads != null && hasText(downloads.cliMacosUrl())
                ? downloads.cliMacosUrl().trim()
                : "https://github.com/flexitech-mm/apiro/releases/download/v" + appVersion + "/apiro-cli-" + appVersion + "-macos-arm64.tar.gz";
        String cliLinux = downloads != null && hasText(downloads.cliLinuxUrl())
                ? downloads.cliLinuxUrl().trim()
                : "https://github.com/flexitech-mm/apiro/releases/download/v" + appVersion + "/apiro-cli-" + appVersion + "-linux-amd64.tar.gz";
        return markdown
                .replace("{{appVersion}}", appVersion)
                .replace("{{releaseUrl}}", releaseUrl)
                .replace("{{sdkVersion}}", sdkVersion)
                .replace("{{desktopWindowsUrl}}", desktopWin)
                .replace("{{desktopMacosUrl}}", desktopMac)
                .replace("{{desktopLinuxUrl}}", desktopLinux)
                .replace("{{cliWindowsUrl}}", cliWin)
                .replace("{{cliMacosUrl}}", cliMac)
                .replace("{{cliLinuxUrl}}", cliLinux);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String normalizeContextPath(String contextPath) {
        if (contextPath == null) {
            return "";
        }
        String trimmed = contextPath.trim();
        if (trimmed.isEmpty() || "/".equals(trimmed)) {
            return "";
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        if (trimmed.isEmpty()) {
            return "";
        }
        return trimmed.startsWith("/") ? trimmed : "/" + trimmed;
    }

    private static String withContextPath(String contextPath, String path) {
        if (contextPath.isEmpty()) {
            return path;
        }
        if (path.equals(contextPath) || path.startsWith(contextPath + "/")) {
            return path;
        }
        return contextPath + path;
    }

    private static String replaceMissingImagePlaceholders(String html) {
        String pass1 = replacePattern(html, PLACEHOLDER_PARAGRAPH, true);
        return replacePattern(pass1, PLACEHOLDER_IMG, false);
    }

    private static String replacePattern(String html, Pattern pattern, boolean wrappedInParagraph) {
        Matcher matcher = pattern.matcher(html);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String imgTag = wrappedInParagraph ? matcher.group(1) : matcher.group(0);
            String src = wrappedInParagraph ? matcher.group(2) : matcher.group(1);
            Matcher altMatcher = ALT_ATTR.matcher(imgTag);
            String alt = altMatcher.find() ? altMatcher.group(1) : "";
            matcher.appendReplacement(out, Matcher.quoteReplacement(renderPlaceholder(src, alt)));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private static String renderPlaceholder(String src, String alt) {
        String resourcePath = "static" + src;
        String captionHtml = alt.isBlank()
                ? "<p class=\"shot-placeholder-caption\">Add a screenshot at <code>" + resourcePath + "</code> to display it here.</p>"
                : "<p class=\"shot-placeholder-caption\">" + alt + "</p>";
        return "<figure class=\"shot shot-placeholder doc-shot-placeholder\">"
                + "<div class=\"shot-placeholder-bar\">"
                + "<span class=\"shot-dots\" aria-hidden=\"true\"><span></span><span></span><span></span></span>"
                + "<code class=\"shot-filename\">" + resourcePath + "</code>"
                + "<span class=\"shot-kind\">Screenshot placeholder</span>"
                + "</div>"
                + "<div class=\"shot-placeholder-body\">"
                + "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\">"
                + "<rect x=\"3\" y=\"5\" width=\"18\" height=\"14\" rx=\"2\"/>"
                + "<circle cx=\"8.5\" cy=\"10\" r=\"1.5\"/>"
                + "<path d=\"M21 16l-5-5-4 4-2-2-7 6\"/>"
                + "</svg>"
                + "<strong class=\"shot-placeholder-title\">" + src + "</strong>"
                + captionHtml
                + "</div>"
                + "</figure>";
    }

    private static void addSection(List<DocPage.Section> sections, String heading, String anchor, StringBuilder text) {
        String normalized = WHITESPACE.matcher(text).replaceAll(" ").trim();
        if (!heading.isEmpty() || !normalized.isEmpty()) {
            sections.add(new DocPage.Section(heading, anchor, normalized));
        }
    }

    private static String slug(String name) {
        return name.startsWith("apiro-") ? name.substring("apiro-".length()) : name;
    }

    private static String uniqueId(String headingText, Map<String, Integer> used) {
        String base = SLUG_REMOVED.matcher(headingText.toLowerCase(Locale.ROOT)).replaceAll("").trim().replace(' ', '-');
        int seen = used.merge(base, 1, Integer::sum) - 1;
        return seen == 0 ? base : base + "-" + seen;
    }

    private static String plain(Node node) {
        StringBuilder out = new StringBuilder();
        node.accept(new AbstractVisitor() {
            @Override
            public void visit(Text text) {
                out.append(text.getLiteral());
            }

            @Override
            public void visit(Code code) {
                out.append(code.getLiteral());
            }

            @Override
            public void visit(SoftLineBreak softLineBreak) {
                out.append(' ');
            }
        });
        return out.toString();
    }
}
