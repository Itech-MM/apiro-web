package io.github.itech_mm.apiro.web.plugins;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import io.github.itech_mm.apiro.web.plugins.PluginItem.ThemePreview;

@Service
public class PluginCatalog {

    private static final List<String> PREFERRED_ORDER = List.of(
            "monolith.modern",
            "nordic.slate",
            "matcha.stone",
            "dusk.graphite",
            "atelier.quiet",
            "classicfy.theme");

    private final List<PluginItem> plugins;

    public PluginCatalog() {
        this.plugins = loadAll();
    }

    public List<PluginItem> plugins() {
        return plugins;
    }

    public Optional<PluginItem> find(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        String normalized = key.strip().toLowerCase(Locale.ROOT);
        for (PluginItem item : plugins) {
            if (item.id().equalsIgnoreCase(normalized) || item.filename().equalsIgnoreCase(normalized)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    private List<PluginItem> loadAll() {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources;
        try {
            resources = resolver.getResources("classpath*:/static/plugins/*.zip");
        } catch (IOException error) {
            throw new UncheckedIOException("Failed to scan static/plugins/*.zip", error);
        }

        List<PluginItem> loaded = new ArrayList<>();
        Map<String, Boolean> seenFilenames = new LinkedHashMap<>();
        for (Resource resource : resources) {
            String filename = resource.getFilename();
            if (filename == null || !filename.endsWith(".zip") || seenFilenames.containsKey(filename)) {
                continue;
            }
            seenFilenames.put(filename, Boolean.TRUE);
            byte[] zipBytes;
            try (InputStream in = resource.getInputStream()) {
                zipBytes = in.readAllBytes();
            } catch (IOException error) {
                throw new UncheckedIOException("Failed to read plugin archive " + filename, error);
            }
            parseArchive(filename, zipBytes).ifPresent(loaded::add);
        }

        loaded.sort(Comparator
                .comparingInt((PluginItem p) -> {
                    int idx = PREFERRED_ORDER.indexOf(p.id());
                    return idx >= 0 ? idx : Integer.MAX_VALUE;
                })
                .thenComparing(PluginItem::name, String.CASE_INSENSITIVE_ORDER));

        return List.copyOf(loaded);
    }

    private Optional<PluginItem> parseArchive(String filename, byte[] zipBytes) {
        Map<String, String> textEntries = new LinkedHashMap<>();
        List<String> archiveFiles = new ArrayList<>();

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName().replace('\\', '/');
                while (name.startsWith("/")) {
                    name = name.substring(1);
                }
                if (name.isEmpty()) {
                    continue;
                }
                archiveFiles.add(name);
                if (name.endsWith(".json") || name.endsWith(".md")) {
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    zis.transferTo(buffer);
                    textEntries.put(name, buffer.toString(StandardCharsets.UTF_8));
                }
                zis.closeEntry();
            }
        } catch (IOException error) {
            return Optional.empty();
        }

        String prefix = detectSingleTopPrefix(archiveFiles);
        Map<String, String> relativeTexts = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : textEntries.entrySet()) {
            String key = prefix.isEmpty() ? e.getKey()
                    : (e.getKey().startsWith(prefix) ? e.getKey().substring(prefix.length()) : e.getKey());
            relativeTexts.put(key, e.getValue());
        }

        String manifestRaw = relativeTexts.get("plugin.json");
        if (manifestRaw == null) {
            return Optional.empty();
        }

        Map<String, Object> manifest = asMap(MiniJson.parse(manifestRaw));
        String id = str(manifest.get("id"), stripExtension(filename));
        String name = str(manifest.get("name"), id);
        String version = str(manifest.get("version"), "1.0.0");
        String apiroReq = str(manifest.get("apiro"), ">=1.0.0");

        Map<String, Object> contributes = asMap(manifest.get("contributes"));

        ThemePreview darkTheme = null;
        ThemePreview lightTheme = null;
        for (Object rawThemeEntry : asList(contributes.get("themes"))) {
            Map<String, Object> ref = asMap(rawThemeEntry);
            String themeFile = str(ref.get("file"), "");
            String themeRaw = relativeTexts.get(themeFile);
            if (themeRaw == null) {
                continue;
            }
            ThemePreview preview = parseTheme(ref, asMap(MiniJson.parse(themeRaw)));
            if ("light".equalsIgnoreCase(preview.base())) {
                lightTheme = preview;
            } else {
                darkTheme = preview;
            }
        }
        if (darkTheme == null && lightTheme != null) {
            darkTheme = lightTheme;
        }
        if (lightTheme == null && darkTheme != null) {
            lightTheme = darkTheme;
        }
        if (darkTheme == null) {
            darkTheme = defaultTheme("dark");
            lightTheme = defaultTheme("light");
        }

        String iconPackId = id + "-icons";
        String iconPackName = name + " Icons";
        Map<String, String> icons = new LinkedHashMap<>();
        List<Object> iconPackRefs = asList(contributes.get("iconPacks"));
        if (!iconPackRefs.isEmpty()) {
            Map<String, Object> iconRef = asMap(iconPackRefs.get(0));
            iconPackId = str(iconRef.get("id"), iconPackId);
            iconPackName = str(iconRef.get("name"), iconPackName);
            String iconFile = str(iconRef.get("file"), "");
            String iconRaw = relativeTexts.get(iconFile);
            if (iconRaw != null) {
                Map<String, Object> iconJson = asMap(MiniJson.parse(iconRaw));
                iconPackName = str(iconJson.get("name"), iconPackName);
                Map<String, Object> iconMap = asMap(iconJson.get("icons"));
                for (Map.Entry<String, Object> iconEntry : iconMap.entrySet()) {
                    if (iconEntry.getValue() instanceof String path && !path.isBlank()) {
                        icons.put(iconEntry.getKey(), path);
                    }
                }
            }
        }

        List<String> fontFamilies = new ArrayList<>();
        for (Object rawFont : asList(contributes.get("fonts"))) {
            String family = str(asMap(rawFont).get("family"), "");
            if (!family.isBlank()) {
                fontFamilies.add(family);
            }
        }
        String fontsLabel = fontFamilies.isEmpty() ? "" : String.join(" / ", fontFamilies);

        String description = extractDescription(relativeTexts.get("README.md"));
        if (description.isEmpty()) {
            description = buildFallbackDescription(darkTheme, lightTheme, icons.size(), fontsLabel);
        }

        return Optional.of(new PluginItem(
                id,
                name,
                version,
                apiroReq,
                filename,
                zipBytes.length,
                formatSize(zipBytes.length),
                description,
                darkTheme,
                lightTheme,
                iconPackId,
                iconPackName,
                Collections.unmodifiableMap(new LinkedHashMap<>(icons)),
                List.copyOf(fontFamilies),
                fontsLabel,
                List.copyOf(archiveFiles)));
    }

    private ThemePreview parseTheme(Map<String, Object> ref, Map<String, Object> theme) {
        Map<String, Object> ui = asMap(theme.get("ui"));
        Map<String, Object> editor = asMap(theme.get("editor"));
        String base = str(theme.get("base"), str(ref.get("base"), "dark"));
        boolean isLight = "light".equalsIgnoreCase(base);

        return new ThemePreview(
                str(theme.get("id"), str(ref.get("id"), base)),
                str(theme.get("name"), str(ref.get("name"), base)),
                base,
                str(ui.get("-fx-background"), isLight ? "#FAFAFB" : "#0D0E11"),
                str(ui.get("-fx-surface"), isLight ? "#FFFFFF" : "#131418"),
                str(ui.get("-fx-border-base"), isLight ? "#E5E7EC" : "#22242C"),
                str(ui.get("-fx-primary"), isLight ? "#14151A" : "#EAECEF"),
                str(ui.get("-app-text-secondary"), isLight ? "#525560" : "#9CA0AC"),
                str(editor.get("background"), isLight ? "#FFFFFF" : "#131418"),
                str(ui.get("-app-muted"), isLight ? "#727684" : "#727684"),
                str(editor.get("token-punctuation"), isLight ? "#5E6270" : "#7D8290"),
                str(editor.get("token-variable"), isLight ? "#2151BA" : "#82B4FA"),
                str(editor.get("token-string"), isLight ? "#147A4B" : "#7CD4A4"),
                str(editor.get("token-number"), isLight ? "#B95711" : "#E3AA68"),
                str(editor.get("token-keyword"), isLight ? "#793EC6" : "#C0A2F5"));
    }

    private ThemePreview defaultTheme(String base) {
        boolean isLight = "light".equalsIgnoreCase(base);
        return new ThemePreview(
                base,
                base,
                base,
                isLight ? "#FAFAFB" : "#0D0E11",
                isLight ? "#FFFFFF" : "#131418",
                isLight ? "#E5E7EC" : "#22242C",
                isLight ? "#14151A" : "#EAECEF",
                isLight ? "#525560" : "#9CA0AC",
                isLight ? "#FFFFFF" : "#131418",
                "#727684",
                isLight ? "#5E6270" : "#7D8290",
                isLight ? "#2151BA" : "#82B4FA",
                isLight ? "#147A4B" : "#7CD4A4",
                isLight ? "#B95711" : "#E3AA68",
                isLight ? "#793EC6" : "#C0A2F5");
    }

    private static String detectSingleTopPrefix(List<String> files) {
        String prefix = null;
        for (String file : files) {
            int slash = file.indexOf('/');
            if (slash < 0) {
                return "";
            }
            String head = file.substring(0, slash + 1);
            if (prefix == null) {
                prefix = head;
            } else if (!prefix.equals(head)) {
                return "";
            }
        }
        return prefix == null ? "" : prefix;
    }

    private static String extractDescription(String readme) {
        if (readme == null || readme.isBlank()) {
            return "";
        }
        StringBuilder paragraph = new StringBuilder();
        for (String rawLine : readme.split("\\R")) {
            String line = rawLine.strip();
            if (line.isEmpty()) {
                if (paragraph.length() > 0) {
                    break;
                }
                continue;
            }
            if (line.startsWith("#") || line.startsWith("-") || line.startsWith("*") || line.startsWith("```")) {
                if (paragraph.length() > 0) {
                    break;
                }
                continue;
            }
            if (paragraph.length() > 0) {
                paragraph.append(' ');
            }
            paragraph.append(line);
        }
        return paragraph.toString()
                .replace("**", "")
                .replace("`", "")
                .strip();
    }

    private static String buildFallbackDescription(
            ThemePreview darkTheme,
            ThemePreview lightTheme,
            int iconCount,
            String fontsLabel) {
        String base = "Includes " + darkTheme.name() + " (Dark) and " + lightTheme.name() + " (Light) with "
                + iconCount + " vector icons";
        return fontsLabel.isEmpty() ? base + "." : base + " and bundled " + fontsLabel + " fonts.";
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format(Locale.ROOT, "%.1f KB", kb);
        }
        return String.format(Locale.ROOT, "%.2f MB", kb / 1024.0);
    }

    private static String stripExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(0, dot) : filename;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value) {
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        return Map.of();
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object value) {
        if (value instanceof List<?> list) {
            return (List<Object>) list;
        }
        return List.of();
    }

    private static String str(Object value, String fallback) {
        if (value instanceof String s && !s.isBlank()) {
            return s;
        }
        return fallback;
    }

    private static final class MiniJson {
        private final String src;
        private int pos;

        private MiniJson(String src) {
            this.src = src;
        }

        static Object parse(String json) {
            if (json == null || json.isBlank()) {
                return Map.of();
            }
            MiniJson parser = new MiniJson(json);
            parser.skipWs();
            return parser.readValue();
        }

        private Object readValue() {
            skipWs();
            if (pos >= src.length()) {
                return null;
            }
            char c = src.charAt(pos);
            return switch (c) {
                case '{' -> readObject();
                case '[' -> readArray();
                case '"' -> readString();
                case 't', 'f' -> readBoolean();
                case 'n' -> readNull();
                default -> readNumber();
            };
        }

        private Map<String, Object> readObject() {
            pos++; // '{'
            Map<String, Object> map = new LinkedHashMap<>();
            skipWs();
            if (pos < src.length() && src.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (pos < src.length()) {
                skipWs();
                String key = readString();
                skipWs();
                if (pos < src.length() && src.charAt(pos) == ':') {
                    pos++;
                }
                Object val = readValue();
                map.put(key, val);
                skipWs();
                if (pos < src.length() && src.charAt(pos) == ',') {
                    pos++;
                    continue;
                }
                if (pos < src.length() && src.charAt(pos) == '}') {
                    pos++;
                }
                break;
            }
            return map;
        }

        private List<Object> readArray() {
            pos++; // '['
            List<Object> list = new ArrayList<>();
            skipWs();
            if (pos < src.length() && src.charAt(pos) == ']') {
                pos++;
                return list;
            }
            while (pos < src.length()) {
                list.add(readValue());
                skipWs();
                if (pos < src.length() && src.charAt(pos) == ',') {
                    pos++;
                    continue;
                }
                if (pos < src.length() && src.charAt(pos) == ']') {
                    pos++;
                }
                break;
            }
            return list;
        }

        private String readString() {
            if (pos >= src.length() || src.charAt(pos) != '"') {
                return "";
            }
            pos++;
            StringBuilder sb = new StringBuilder();
            while (pos < src.length()) {
                char c = src.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\' && pos < src.length()) {
                    char esc = src.charAt(pos++);
                    switch (esc) {
                        case '"', '\\', '/' -> sb.append(esc);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (pos + 4 <= src.length()) {
                                sb.append((char) Integer.parseInt(src.substring(pos, pos + 4), 16));
                                pos += 4;
                            }
                        }
                        default -> sb.append(esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        private Boolean readBoolean() {
            if (src.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (src.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            return Boolean.FALSE;
        }

        private Object readNull() {
            if (src.startsWith("null", pos)) {
                pos += 4;
            }
            return null;
        }

        private Number readNumber() {
            int start = pos;
            while (pos < src.length()) {
                char c = src.charAt(pos);
                if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') {
                    pos++;
                } else {
                    break;
                }
            }
            String token = src.substring(start, pos);
            try {
                if (token.indexOf('.') >= 0 || token.indexOf('e') >= 0 || token.indexOf('E') >= 0) {
                    return Double.parseDouble(token);
                }
                return Long.parseLong(token);
            } catch (NumberFormatException ignored) {
                return 0L;
            }
        }

        private void skipWs() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
                pos++;
            }
        }
    }
}
