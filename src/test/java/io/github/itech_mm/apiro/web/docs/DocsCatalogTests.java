package io.github.itech_mm.apiro.web.docs;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class DocsCatalogTests {

    private final DocsCatalog catalog = new DocsCatalog(
            new DocsProperties(List.of("apiro-desktop", "apiro-cli", "apiro-sdk")));

    @Test
    void loadsPagesInConfiguredOrder() {
        assertThat(catalog.pages()).extracting(DocPage::slug).containsExactly("desktop", "cli", "sdk");
        assertThat(catalog.pages()).extracting(DocPage::title).containsExactly("Apiro Desktop", "Apiro CLI", "Apiro SDK");
    }

    @Test
    void linksBetweenPagesPointToDocsUrls() {
        String html = catalog.find("cli").orElseThrow().html();
        assertThat(html).contains("href=\"/docs/desktop\"").contains("href=\"/docs/sdk\"");
        assertThat(html).doesNotContain(".md\"");
    }

    @Test
    void headingsGetIdsThatMatchTheContentsLinks() {
        String html = catalog.find("cli").orElseThrow().html();
        assertThat(html).contains("id=\"create-a-project\"").contains("href=\"#create-a-project\"");
        String sdk = catalog.find("sdk").orElseThrow().html();
        assertThat(sdk).contains("id=\"1-add-the-dependency\"").contains("id=\"1-add-the-dependency-1\"")
                .contains("id=\"build-an-sdk-for-your-language\"")
                .contains("https://github.com/Itech-MM/apiro-sdk/blob/main/docs/building-an-sdk.md");
    }

    @Test
    void hidesAuthorNotes() {
        for (DocPage page : catalog.pages()) {
            assertThat(page.html()).doesNotContain("TODO").doesNotContain("<!--");
        }
    }

    @Test
    void rendersTables() {
        assertThat(catalog.find("cli").orElseThrow().html()).contains("<table>");
    }

    @Test
    void rendersDesktopScreenshotsAndCliTerminalCodeBlocksWithoutPlaceholders() {
        String desktop = catalog.find("desktop").orElseThrow().html();
        assertThat(desktop)
                .doesNotContain("shot-placeholder")
                .contains("/images/desktop/desktop-mocks.png")
                .contains("/images/desktop/desktop-window.png")
                .contains("width=\"1279\"");
        String cli = catalog.find("cli").orElseThrow().html();
        assertThat(cli)
                .doesNotContain("shot-placeholder")
                .doesNotContain("/images/desktop/")
                .contains("language-terminal")
                .contains("apiro scenario run")
                .contains("apiro mock list")
                .contains("apiro doctor shop");
    }

    @Test
    void searchFindsSectionsAndRanksHeadingMatchesFirst() {
        List<SearchHit> hits = catalog.search("environments");
        assertThat(hits).isNotEmpty();
        assertThat(hits.get(0).heading()).isEqualTo("Environments");
        assertThat(catalog.search("mock profile")).isNotEmpty();
        assertThat(catalog.search("before send")).isNotEmpty();
        assertThat(catalog.search("")).isEmpty();
        assertThat(catalog.search("zzzzqqqq")).isEmpty();
    }

    @Test
    void opensExternalLinksInNewTabExceptDownloads() {
        String desktop = catalog.find("desktop").orElseThrow().html();
        assertThat(desktop).contains("href=\"https://github.com/flexitech-mm/apiro/releases/tag/v1.0.0\" target=\"_blank\" rel=\"noopener noreferrer\"");
        assertThat(desktop).contains("href=\"https://github.com/flexitech-mm/apiro/releases/download/v1.0.0/Apiro-1.0.0-linux-amd64.deb\" download=\"\"");
        assertThat(desktop).doesNotContain("Apiro-1.0.0-linux-amd64.deb\" target=\"_blank\"");

        String cli = catalog.find("cli").orElseThrow().html();
        assertThat(cli).contains("href=\"https://github.com/flexitech-mm/apiro/releases/download/v1.0.0/apiro-cli-1.0.0-linux-amd64.tar.gz\" download=\"\"");
        assertThat(cli).doesNotContain("apiro-cli-1.0.0-linux-amd64.tar.gz\" target=\"_blank\"");
    }

    @Test
    void prefixesDocImagesAndInternalLinksWithContextPath() {
        DocsProperties props = new DocsProperties(List.of("apiro-desktop", "apiro-cli", "apiro-sdk"));

        DocsCatalog prefixed = new DocsCatalog(props, "/apiro/");
        assertThat(prefixed.find("desktop").orElseThrow().html())
                .contains("src=\"/apiro/images/desktop/desktop-window.png?v=")
                .contains("src=\"/apiro/images/desktop/desktop-mocks.png?v=");
        assertThat(prefixed.find("cli").orElseThrow().html())
                .contains("href=\"/apiro/docs/desktop\"")
                .contains("href=\"/apiro/docs/sdk\"");

        DocsCatalog root = new DocsCatalog(props, "/");
        assertThat(root.find("desktop").orElseThrow().html())
                .contains("src=\"/images/desktop/desktop-window.png?v=")
                .doesNotContain("src=\"//images/");
        assertThat(root.find("cli").orElseThrow().html())
                .contains("href=\"/docs/desktop\"");
    }
}
