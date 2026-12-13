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
        assertThat(sdk).contains("id=\"1-add-the-dependency\"").contains("id=\"1-add-the-dependency-1\"");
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
    void rendersPlaceholdersForMissingScreenshotsWithImageNames() {
        String desktop = catalog.find("desktop").orElseThrow().html();
        assertThat(desktop).contains("shot-placeholder").contains("/images/desktop/desktop-mocks.png");
        String cli = catalog.find("cli").orElseThrow().html();
        assertThat(cli).contains("shot-placeholder").contains("/images/desktop/cli-mock.png");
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
}
