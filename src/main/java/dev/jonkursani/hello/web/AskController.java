package dev.jonkursani.hello.web;

import jakarta.validation.constraints.Size;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AskController {
    private final ChatClient chat;

    // 1. Spring-u e jep Builder-in, të lidhur
    //    me adresën dhe çelësin e properties
    public AskController(ChatClient.Builder chat) {
        this.chat = chat.build();
    }

    // GET /api/ask?q=What is REST?
    // mbi 300 shkronja: 400, para se të thirret modeli
    @GetMapping("/api/ask")
    public String ask(@RequestParam @Size(max = 300) String q) {
        // sfida 2: ora para thirrjes
        long start = System.currentTimeMillis();

        // 2. udhëzimi, pyetja, kërkesa, teksti
        String answer = chat.prompt()
                .system("Përgjigju shqip, me një fjali.")
                .user(q)
                .call()
                .content(); // choices[0].message.content

        // sfida 2: sa zgjati, në console-n e IntelliJ
        long ms = System.currentTimeMillis() - start;
        IO.println("AI: " + ms + " ms");

        return answer;
    }
}
