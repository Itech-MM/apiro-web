package io.github.itech_mm.apiro.web.plugins;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public record PluginItem(
        String id,
        String name,
        String version,
        String apiroRequirement,
        String filename,
        long sizeBytes,
        String formattedSize,
        String description,
        ThemePreview darkTheme,
        ThemePreview lightTheme,
        String iconPackId,
        String iconPackName,
        Map<String, String> icons,
        List<String> fontFamilies,
        String fontsLabel,
        List<String> archiveFiles) {

    public List<ThemePreview> themes() {
        return List.of(darkTheme, lightTheme);
    }

    public String searchText() {
        StringBuilder sb = new StringBuilder();
        appendPart(sb, id);
        appendPart(sb, name);
        appendPart(sb, filename);
        appendPart(sb, description);
        if (darkTheme != null) {
            appendPart(sb, darkTheme.name());
            appendPart(sb, darkTheme.id());
        }
        if (lightTheme != null) {
            appendPart(sb, lightTheme.name());
            appendPart(sb, lightTheme.id());
        }
        appendPart(sb, iconPackId);
        appendPart(sb, iconPackName);
        appendPart(sb, fontsLabel);
        return sb.toString().toLowerCase(Locale.ROOT);
    }

    private static void appendPart(StringBuilder sb, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(value.strip());
    }

    public record ThemePreview(
            String id,
            String name,
            String base,
            String background,
            String surface,
            String borderBase,
            String primary,
            String textSecondary,
            String editorBackground,
            String muted,
            String tokenPunctuation,
            String tokenKey,
            String tokenString,
            String tokenNumber,
            String tokenKeyword) {
    }
}
