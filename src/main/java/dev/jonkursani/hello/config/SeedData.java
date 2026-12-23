package dev.jonkursani.hello.config;

import dev.jonkursani.hello.domain.AppUser;
import dev.jonkursani.hello.domain.Author;
import dev.jonkursani.hello.domain.Quote;
import dev.jonkursani.hello.domain.Tag;
import dev.jonkursani.hello.repository.AppUserRepository;
import dev.jonkursani.hello.repository.AuthorRepository;
import dev.jonkursani.hello.repository.QuoteRepository;
import dev.jonkursani.hello.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SeedData implements CommandLineRunner {
    private final AuthorRepository authorRepository;
    private final TagRepository tagRepository;
    private final PasswordEncoder encoder;
    private final AppUserRepository users;
    private final QuoteRepository quotes;

    @Override
    public void run(String... args) throws Exception {
        // Seed data here
        if (authorRepository.count() == 0) {
            String[] names = {"Xhema", "Leuk", "Lorik", "Drin"};

            for (String name : names) {
                var author = new Author();
                author.setName(name);
                authorRepository.save(author);
            }
        }

        if (tagRepository.count() == 0) {
            String[] names = {"dija", "leximi", "jeta", "programimi"};

            for (String name : names) {
                var tag = new Tag();
                tag.setName(name);
                tagRepository.save(tag);
            }
        }

        // 4. përdoruesit: secili veç, nëse s'ekziston
        addUser("arta", "arta123", "USER");
        addUser("besi", "besi123", "ADMIN");

        // 5. Quotes
        addQuotes();
    }

    private void addUser(String username, String password, String role) {
        // kontrolli për secilin, jo për tabelën
        if (users.existsByUsername(username)) {
            return;
        }

//        var user = new AppUser();
//        user.setUsername(username);
//        // 5. në databazë shkon hash-i, jo "arta123"
//        user.setPassword(encoder.encode(password));
//        user.setRole("USER");

        // Builder
        var user = AppUser.builder()
                .username(username)
                .password(encoder.encode(password))
                // "ADMIN", jo "ROLE_ADMIN": .roles(...) e shton prefiksin
                .role(role)
                .build();

        users.save(user);
    }

    private void addQuotes() {
        // 1. i kemi tashmë: mos i shto prapë
        if (quotes.count() >= 30) {
            return;
        }

        // 2. temat, dhe autorët nga databaza
        String[] topics = {"Java", "Spring", "leximin", "punën", "kohën"};
        List<Author> authorsFromDb = authorRepository.findAll();

        // 3. tema dhe autori ndërrojnë me radhë
        for (int i = 1; i <= 30; i++) {
            var quote = new Quote();
            quote.setText("Shënimi " + i + " për " + topics[i % topics.length]);
            quote.setAuthor(authorsFromDb.get(i % authorsFromDb.size()));
            quote.setCreatedBy("arta");
            quotes.save(quote);
        }
    }
}
