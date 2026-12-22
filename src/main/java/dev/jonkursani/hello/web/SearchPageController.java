package dev.jonkursani.hello.web;

import dev.jonkursani.hello.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class SearchPageController {
    private final AuthorRepository authors;

    @GetMapping("/pages/search")
    public String search(Model model) {
        model.addAttribute("authors", authors.findAll(Sort.by("name")));
        return "search";
    }
}
