package io.github.itech_mm.apiro.web.plugins;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PluginsController {

    private static final int MAX_QUERY_LENGTH = 100;

    private final PluginCatalog catalog;

    public PluginsController(PluginCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/plugins")
    public String index(
            @RequestParam(name = "plugin", required = false) String plugin,
            @RequestParam(name = "q", defaultValue = "") String q,
            Model model) {
        String query = q.strip();
        if (query.length() > MAX_QUERY_LENGTH) {
            query = query.substring(0, MAX_QUERY_LENGTH);
        }

        List<PluginItem> plugins = catalog.plugins();
        PluginItem active = catalog.find(plugin)
                .orElse(firstMatching(plugins, query));

        model.addAttribute("plugins", plugins);
        model.addAttribute("active", active);
        model.addAttribute("query", query);
        return "plugins/index";
    }

    private static PluginItem firstMatching(List<PluginItem> plugins, String query) {
        if (plugins.isEmpty()) {
            return null;
        }
        if (query.isEmpty()) {
            return plugins.get(0);
        }
        String[] terms = query.toLowerCase(Locale.ROOT).split("\\s+");
        for (PluginItem item : plugins) {
            String haystack = item.searchText();
            boolean matchesAll = true;
            for (String term : terms) {
                if (!term.isEmpty() && !haystack.contains(term)) {
                    matchesAll = false;
                    break;
                }
            }
            if (matchesAll) {
                return item;
            }
        }
        return plugins.get(0);
    }
}
