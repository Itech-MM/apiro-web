package io.github.itech_mm.apiro.web.plugins;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PluginsController {

    private final PluginCatalog catalog;

    public PluginsController(PluginCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/plugins")
    public String index(@RequestParam(name = "plugin", required = false) String plugin, Model model) {
        List<PluginItem> plugins = catalog.plugins();
        PluginItem active = catalog.find(plugin)
                .orElse(plugins.isEmpty() ? null : plugins.get(0));
        model.addAttribute("plugins", plugins);
        model.addAttribute("active", active);
        return "plugins/index";
    }
}
