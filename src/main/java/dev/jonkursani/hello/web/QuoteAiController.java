package dev.jonkursani.hello.web;

import dev.jonkursani.hello.dto.ExplainResponse;
import dev.jonkursani.hello.dto.TagIdeasResponse;
import dev.jonkursani.hello.dto.TranslateResponse;
import dev.jonkursani.hello.service.QuoteAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class QuoteAiController {
    private final QuoteAiService ai;

    // GET /api/quotes/1/explain
    @GetMapping("/api/quotes/{id}/explain")
    public ExplainResponse explain(@PathVariable Long id) {
        return ai.explain(id);
    }

    // sfida 1: GET /api/quotes/1/translate
    @GetMapping("/api/quotes/{id}/translate")
    public TranslateResponse translate(@PathVariable Long id) {
        return ai.translate(id);
    }

    @GetMapping("/api/quotes/{id}/tag-ideas")
    public TagIdeasResponse tagIdeas(@PathVariable Long id) {
        return ai.tagIdeas(id);
    }
}
