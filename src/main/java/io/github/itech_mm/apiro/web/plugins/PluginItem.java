package io.github.itech_mm.apiro.web.plugins;

import java.util.List;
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
