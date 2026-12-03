package dev.jonkursani.hello.web;

import dev.jonkursani.hello.domain.Author;
import dev.jonkursani.hello.dto.AuthorResponse;
import dev.jonkursani.hello.repository.AuthorRepository;
import dev.jonkursani.hello.service.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorApiController {
    private final AuthorRepository authors;

    // GET /api/authors/1 => {"id":1,"name":"...","quoteCount":2}
    @GetMapping("/{id}")
    @Transactional(readOnly = true) // getQuotes() është lazy: duhet brenda transaksionit
    public AuthorResponse one(@PathVariable Long id) {
        Author author = authors.findById(id)
                .orElseThrow(() -> new NotFoundException("Autori nuk u gjet"));
        return AuthorResponse.from(author);
    }
}
