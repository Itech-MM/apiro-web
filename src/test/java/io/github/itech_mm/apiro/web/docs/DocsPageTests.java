package io.github.itech_mm.apiro.web.docs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DocsPageTests {

    @Autowired
    private MockMvc mockMvc;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Test
    void docsRedirectsToTheFirstPage() throws Exception {
        mockMvc.perform(get("/docs")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/docs/desktop"));
    }

    @Test
    void showsAPageWithItsSidebar() throws Exception {
        mockMvc.perform(get("/docs/cli"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<h1 id=\"apiro-cli\">Apiro CLI</h1>")))
                .andExpect(content().string(containsString("Apiro SDK")));
    }

    @Test
    void unknownPageIsNotFound() throws Exception {
        mockMvc.perform(get("/docs/unknown")).andExpect(status().isNotFound());
    }

    @Test
    void searchListsMatches() throws Exception {
        mockMvc.perform(get("/docs/search").param("q", "token"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/docs/sdk#the-access-token")));
        mockMvc.perform(get("/docs/search").param("q", "zzzzqqqq"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No results")));
    }

    @Test
    void prefixesRenderedDocImagesAndLinksWithConfiguredContextPath() throws Exception {
        String prefix = contextPath == null ? "" : contextPath.trim().replaceAll("/+$", "");
        mockMvc.perform(get("/docs/desktop"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("src=\"" + prefix + "/images/desktop/desktop-window.png?v=")));
        mockMvc.perform(get("/docs/cli"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"" + prefix + "/docs/desktop\"")));
    }
}
