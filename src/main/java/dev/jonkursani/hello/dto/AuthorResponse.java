package dev.jonkursani.hello.dto;

import dev.jonkursani.hello.domain.Author;

// autori pa listën e thënieve: vetëm sa i ka (pa kullën autor -> thënie -> autor ...)
public record AuthorResponse(Long id, String name, int quoteCount) {

    public static AuthorResponse from(Author author) {
        return new AuthorResponse(author.getId(), author.getName(), author.getQuotes().size());
    }
}
