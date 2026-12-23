package dev.jonkursani.hello.service;

import dev.jonkursani.hello.domain.Quote;
import dev.jonkursani.hello.domain.Tag;
import dev.jonkursani.hello.dto.QuoteRequest;
import dev.jonkursani.hello.dto.QuoteResponse;
import dev.jonkursani.hello.repository.AuthorRepository;
import dev.jonkursani.hello.repository.QuoteRepository;
import dev.jonkursani.hello.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Nje vend per rregullat: e thirrin edhe REST-i edhe faqet
@Service
@RequiredArgsConstructor
public class QuoteService {
    private final QuoteRepository quotes;
    private final AuthorRepository authors;
    private final TagRepository tags;

    @Transactional(readOnly = true)
    public List<QuoteResponse> findAll() {
        return toResponses(quotes.findAll(Sort.by("id")));
    }

    @Transactional(readOnly = true)
    public QuoteResponse findById(Long id) {
        return QuoteResponse.from(load(id));
    }

    @Transactional
    public QuoteResponse create(QuoteRequest request, String name) {
        // 1. entitet i ri, id e jep databaza
        var quote = new Quote();
        quote.setCreatedBy(name);
        // 2. fushat nga DTO
        apply(request, quote);
        // 3. ruaje, kthe DTO
        return QuoteResponse.from(quotes.save(quote));
    }

    @Transactional
    public QuoteResponse update(Long id, QuoteRequest request, String username) {
        var quote = load(id);

        // 1. vetëm kush e shkroi mundet me modifiku
        if (!username.equals(quote.getCreatedBy())) {
            throw new AccessDeniedException("Thënia është e " + quote.getCreatedBy());
        }

        apply(request, quote);
        // 4. pa save: @Transactional e shkruan ndryshimin
        return QuoteResponse.from(quote);
    }

    // annotation based authorization
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void delete(Long id) {
        quotes.delete(load(id));
    }

    // entiteti -> QuoteRequest, per formen e edit-it
    @Transactional(readOnly = true)
    public QuoteRequest findForEdit(Long id) {
        var quote = load(id);
        // 1. tag-et si id
        Set<Long> tagIds = new HashSet<>();
        for (Tag tag : quote.getTags()) {
            tagIds.add(tag.getId());
        }
        // 2. autori si id
        Long authorId = quote.getAuthor().getId();
        return new QuoteRequest(quote.getText(), authorId, tagIds, quote.getYear());
    }

    // query-t qe i kishte QuoteController, tani me DTO

    @Transactional(readOnly = true)
    public List<QuoteResponse> findByAuthor(String author) {
        return toResponses(quotes.findByAuthorNameIgnoreCase(author));
    }

    // GET /api/authors/1/quotes
    @Transactional(readOnly = true)
    public List<QuoteResponse> findByAuthorId(Long authorId) {
        // 1. autori s'ekziston: 404, jo listë bosh
        if (!authors.existsById(authorId)) {
            throw new NotFoundException("Autori nuk u gjet");
        }
        // 2. thëniet e tij, më e reja e para, si DTO
        return toResponses(quotes.findByAuthorIdOrderByIdDesc(authorId));
    }

    @Transactional(readOnly = true)
    public List<QuoteResponse> search(String text, String authorName) {
        List<QuoteResponse> response = new ArrayList<>();
        // "" përputhet me çdo rresht: më pak se 2 shkronja => [] (SPEC §9, live search)
        if (text.strip().length() < 2 && authorName.strip().length() < 2) {
            return response;
        }

        var quotesFromDb = quotes.findTop10ByTextContainingIgnoreCaseOrAuthorNameContainingIgnoreCaseOrderByIdDesc(text, authorName);
        return toResponses(quotesFromDb);
    }

    @Transactional(readOnly = true)
    public long countByAuthor(String author) {
        return quotes.countByAuthorName(author);
    }

    @Transactional(readOnly = true)
    public QuoteResponse latest(String author) {
        return quotes.findFirstByAuthorNameIgnoreCaseOrderByIdDesc(author)
                .map(QuoteResponse::from)
                .orElseThrow(() -> new NotFoundException("Autori nuk u gjet"));
    }

    @Transactional(readOnly = true)
    public List<QuoteResponse> sortedBy(String by, String dir) {
        return toResponses(quotes.findAll(Sort.by(Sort.Direction.fromString(dir), by)));
    }

    @Transactional(readOnly = true)
    public Page<QuoteResponse> pages(int page, int size) {
        return quotes.findAll(PageRequest.of(page, size, Sort.by("id")))
                .map(QuoteResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<QuoteResponse> filter(String text, Long authorId,
                                      String sort, int page, int size) {
        // 1. numrat nga URL-ja, brenda kufijve
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 50);
        // 2. cila faqe, sa rreshta, si renditen
        Pageable pageable = PageRequest.of(safePage, safeSize, sortFor(sort));
        // 3. databaza filtron, rendit dhe pret faqen
        Page<Quote> result = quotes.findFiltered(text.strip(), authorId, pageable);
        // 4. entitetet -> DTO; numrat e faqes mbeten
        return result.map(QuoteResponse::from);
    }

    // per create dhe update: DTO -> entitet, ne nje vend
    private void apply(QuoteRequest request, Quote quote) {
        var author = authors.findById(request.authorId())
                .orElseThrow(() -> new NotFoundException("Autori nuk u gjet"));
        quote.setText(request.text());
        quote.setYear(request.year());
        quote.setAuthor(author);
        // tag-et: asnje, ose ato me keto id
        Set<Long> tagIds = request.tagIds() == null ? Set.of() : request.tagIds();
        quote.setTags(new HashSet<>(tags.findAllById(tagIds)));
    }

    private Quote load(Long id) {
        return quotes.findById(id)
                .orElseThrow(() -> new NotFoundException("Thenia nuk u gjet"));
    }

    private List<QuoteResponse> toResponses(List<Quote> list) {
        List<QuoteResponse> result = new ArrayList<>();
        for (Quote quote : list) {
            result.add(QuoteResponse.from(quote));
        }
        return result;
    }

    private Sort sortFor(String sort) {
        // e reja e para; ndan edhe barazimet
        Sort newest = Sort.by("id").descending();
        return switch (sort) {
            // ?sort=author: autori, pastaj e reja
            case "author" -> Sort.by("author.name").and(newest);
            // ?sort=text
            case "text" -> Sort.by("text").and(newest);
            // ?sort=oldest
            case "oldest" -> Sort.by("id").ascending();
            // çdo tekst tjetër
            default -> newest;
        };
    }
}