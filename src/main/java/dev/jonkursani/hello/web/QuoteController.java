package dev.jonkursani.hello.web;

import dev.jonkursani.hello.dto.QuoteRequest;
import dev.jonkursani.hello.dto.QuoteResponse;
import dev.jonkursani.hello.service.QuoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/quotes")
@RequiredArgsConstructor
public class QuoteController {
    // controller-i njeh vetem service-in, jo repository-t
    private final QuoteService service;

    // GET /api/quotes
    @GetMapping
    public List<QuoteResponse> all() {
        return service.findAll();
    }

    // GET /api/quotes/1
    @GetMapping("/{id}")
    public QuoteResponse one(@PathVariable Long id) {
        return service.findById(id);
    }

    // GET /api/quotes/filter?text=java&sort=text
    @GetMapping("/filter")
    public PagedModel<QuoteResponse> filter(
            @RequestParam(defaultValue = "") String text,
            @RequestParam(required = false) Long authorId,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        // 1. faqja nga service-i
        Page<QuoteResponse> result = service.filter(text, authorId, sort, page, size);
        // 2. JSON: content + page
        return new PagedModel<>(result);
    }

    // POST /api/quotes {"text":"...","authorId":1,"tagIds":[2,3],"year":1597}
    @PostMapping
    public ResponseEntity<QuoteResponse> create(@Valid @RequestBody QuoteRequest request, Authentication auth) {
        // 1. ruaje
        QuoteResponse createdQuote = service.create(request, auth.getName());
        // 2. adresa e thënies së re
        URI location = URI.create("/api/quotes/" + createdQuote.id());
        // 3. 201 + Location + trupi
        return ResponseEntity.created(location).body(createdQuote);
    }

    // PUT /api/quotes/1
    @PutMapping("/{id}")
    public QuoteResponse update(@PathVariable Long id,
                                @Valid @RequestBody QuoteRequest request,
                                Authentication auth) {
        return service.update(id, request, auth.getName());
    }

    // DELETE /api/quotes/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // GET /api/quotes/by-author?author=Jon
    @GetMapping("/by-author")
    public List<QuoteResponse> byAuthor(@RequestParam String author) {
        return service.findByAuthor(author);
    }

    // GET /api/quotes/search?q=dija => maks. 10, teksti OSE emri i autorit; pa rezultate => []
    // pa ?q= (ose ?q= bosh nga fusha e kërkimit) => 200 [], jo 400
    @GetMapping("/search")
    public ResponseEntity<List<QuoteResponse>> search(@RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(service.search(q, q));
    }

    // GET /api/quotes/count?author=Jon
    @GetMapping("/count")
    public long count(@RequestParam String author) {
        return service.countByAuthor(author);
    }

    // GET /api/quotes/latest?author=Jon
    @GetMapping("/latest")
    public QuoteResponse latest(@RequestParam String author) {
        return service.latest(author);
    }

    // GET /api/quotes/sorted-by?by=author&dir=desc
    @GetMapping("/sorted-by")
    public List<QuoteResponse> sortedBy(@RequestParam String by, @RequestParam String dir) {
        return service.sortedBy(by, dir);
    }

    // GET /api/quotes/pages?page=0&size=2
    @GetMapping("/pages")
    public Page<QuoteResponse> pages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {
        return service.pages(page, size);
    }
}
