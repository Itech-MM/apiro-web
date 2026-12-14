package io.github.itech_mm.apiro.web.site;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class HomePageTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SiteProperties site;

    @Test
    void showsSetupForTheCurrentSdkVersion() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(containsString("apiro-spring-boot-starter")))
                .andExpect(content().string(containsString("&lt;version&gt;" + site.sdkVersion() + "&lt;/version&gt;")))
                .andExpect(content().string(containsString("data-theme=\"dark\"")))
                .andExpect(content().string(containsString("hero-section-bg.png")))
                .andExpect(content().string(containsString("hero-spotlights")))
                .andExpect(content().string(containsString("home-main-window.png")))
                .andExpect(content().string(containsString("home-import.png")))
                .andExpect(content().string(containsString("home-scenario.png")))
                .andExpect(content().string(containsString("home-mocks.png")))
                .andExpect(content().string(containsString("workbench-tabs")))
                .andExpect(content().string(containsString("wb-tab-workspace")))
                .andExpect(content().string(containsString("wb-tab-features")))
                .andExpect(content().string(containsString("wb-tab-workflows")))
                .andExpect(content().string(containsString("wb-tab-mocks")))
                .andExpect(content().string(containsString("cli-terminal")))
                .andExpect(content().string(containsString("cli-tabs")))
                .andExpect(content().string(containsString("community-sdks")))
                .andExpect(content().string(containsString("https://github.com/Itech-MM/apiro-sdk/blob/main/docs/building-an-sdk.md")))
                .andExpect(content().string(containsString("https://github.com/itech-framework/core")))
                .andExpect(content().string(containsString("F3 Framework")))
                .andExpect(content().string(not(containsString("shot-placeholder"))));
    }

    @Test
    void showsV1DownloadsAndOpensExternalNonDownloadLinksInNewTab() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(site.downloads().desktopLinuxUrl())))
                .andExpect(content().string(containsString(site.downloads().desktopMacosUrl())))
                .andExpect(content().string(containsString(site.downloads().desktopWindowsUrl())))
                .andExpect(content().string(containsString(site.downloads().cliLinuxUrl())))
                .andExpect(content().string(containsString(site.downloads().cliMacosUrl())))
                .andExpect(content().string(containsString(site.downloads().cliWindowsUrl())))
                .andExpect(content().string(containsString(site.releaseUrl())))
                .andExpect(content().string(containsString("target=\"_blank\"")))
                .andExpect(content().string(not(containsString(site.downloads().desktopLinuxUrl() + "\" target=\"_blank\""))));
    }
}
