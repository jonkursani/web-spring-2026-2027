package dev.jonkursani.hello.service;

import dev.jonkursani.hello.dto.ExplainResponse;
import dev.jonkursani.hello.dto.QuoteResponse;
import dev.jonkursani.hello.dto.TranslateResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class QuoteAiService {
    private final ChatClient chat;
    private final QuoteService quotes;

    public QuoteAiService(ChatClient.Builder chat, QuoteService quotes) {
        this.chat = chat.build();
        this.quotes = quotes;
    }

    // GET /api/quotes/1/explain
    public ExplainResponse explain(Long id) {
        // 1. thënia nga databaza; 404 nëse s'ka
        QuoteResponse quote = quotes.findById(id);

        // 2. pyetja, me të dhënat tona brenda
        String question = "Shpjego thënien \"" + quote.text() + "\" të " + quote.authorName() + ".";

        // 3. modeli e shkruan shpjegimin
        String explanation = chat.prompt()
                .system("Përgjigju shqip, me dy fjali, për studentë.")
                .user(question)
                .call()
                .content();

        // 4. JSON: thënia dhe shpjegimi
        return new ExplainResponse(quote.id(), quote.text(), explanation);
    }

    // sfida 1: GET /api/quotes/1/translate
    public TranslateResponse translate(Long id) {
        // 1. thënia nga databaza; 404 nëse s'ka
        QuoteResponse quote = quotes.findById(id);

        // 2. udhëzimi anglisht, teksti ynë si pyetje
        String english = chat.prompt()
                .system("Translate to English. Only the translation.")
                .user(quote.text())
                .call()
                .content();

        return new TranslateResponse(quote.id(), quote.text(), english);
    }
}
