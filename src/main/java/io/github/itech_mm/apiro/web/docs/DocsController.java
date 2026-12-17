package io.github.itech_mm.apiro.web.docs;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DocsController {

    private static final int MAX_QUERY_LENGTH = 100;

    private final DocsCatalog catalog;

    public DocsController(DocsCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/docs")
    public String index() {
        if (catalog.pages().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/docs/" + catalog.pages().get(0).slug();
    }

    @GetMapping("/docs/v1")
    public String versionedIndex() {
        return index();
    }

    @GetMapping("/docs/v1/{slug}")
    public String versionedPage(@PathVariable("slug") String slug) {
        DocPage page = catalog.find(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return "redirect:/docs/" + page.slug();
    }

    @GetMapping("/docs/{slug}")
    public String page(@PathVariable("slug") String slug, Model model) {
        DocPage page = catalog.find(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("pages", catalog.pages());
        model.addAttribute("active", page.slug());
        model.addAttribute("page", page);
        model.addAttribute("query", "");
        return "docs/page";
    }

    @GetMapping("/docs/search")
    public String search(@RequestParam(name = "q", defaultValue = "") String q, Model model) {
        String query = q.strip();
        if (query.length() > MAX_QUERY_LENGTH) {
            query = query.substring(0, MAX_QUERY_LENGTH);
        }
        model.addAttribute("pages", catalog.pages());
        model.addAttribute("active", "");
        model.addAttribute("query", query);
        model.addAttribute("hits", catalog.search(query));
        return "docs/search";
    }
}
