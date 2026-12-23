package dev.jonkursani.hello.repository;

import dev.jonkursani.hello.domain.Quote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuoteRepository extends JpaRepository<Quote, Long> {
    // findAll()
    // findById()
    // save()
    // deleteById()

    // select * from quote where author.name = ?
    List<Quote> findByAuthorName(String author);
    List<Quote> findByAuthorNameIgnoreCase(String author);

    // select * from quote where text like ?
    List<Quote> findByTextContainingIgnoreCase(String text);

    // select count(*) from quote where author.name = ?
    long countByAuthorName(String author);

    // select * from quote where author.name = ? order by id desc limit 1
    Optional<Quote> findFirstByAuthorNameOrderByIdDesc(String author);
    Optional<Quote> findFirstByAuthorNameIgnoreCaseOrderByIdDesc(String author);

    // JPQL => Jakarta Persistence Query Language
    @Query("select q from Quote q where length(q.text) <= :max order by q.id")
    List<Quote> findShort(@Param("max") int max);

    // 10 më të rejat ku teksti OSE emri i autorit e përmban (pa dallim shkronjash)
    List<Quote> findTop10ByTextContainingIgnoreCaseOrAuthorNameContainingIgnoreCaseOrderByIdDesc(String text, String authorName);

    List<Quote> findByCreatedBy(String username);

    // thëniet e një autori, më e reja e para
    List<Quote> findByAuthorIdOrderByIdDesc(Long authorId);

    @Query("""
    select q from Quote q
    where lower(q.text) like lower(concat('%', :text, '%'))
    and (:authorId is null or q.author.id = :authorId)
    """)
    Page<Quote> findFiltered(
            @Param("text") String text,
            @Param("authorId") Long authorId,
            // faqja, renditja: e fundit
            Pageable pageable);
}