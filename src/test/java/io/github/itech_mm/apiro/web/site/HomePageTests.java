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
                .andExpect(content().string(containsString("home-main-window.png")))
                .andExpect(content().string(containsString("home-mocks.png")));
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
