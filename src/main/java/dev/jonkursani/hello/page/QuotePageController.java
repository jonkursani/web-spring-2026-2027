package dev.jonkursani.hello.page;

import dev.jonkursani.hello.domain.Author;
import dev.jonkursani.hello.domain.Tag;
import dev.jonkursani.hello.dto.QuoteRequest;
import dev.jonkursani.hello.dto.QuoteResponse;
import dev.jonkursani.hello.repository.AuthorRepository;
import dev.jonkursani.hello.repository.TagRepository;
import dev.jonkursani.hello.service.QuoteService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;

//@RestController // API
@Controller // HTML (Thymeleaf)
@RequestMapping("/pages")
@RequiredArgsConstructor
public class QuotePageController {
    private final QuoteService service;
    private final AuthorRepository authorRepository;
    private final TagRepository tagRepository;

    // ne model per cdo faqe te ketij controller-i (edhe kur forma kthehet me gabime)
    @ModelAttribute("authors")
    public List<Author> authors() {
        return authorRepository.findAll();
    }

    @ModelAttribute("tags")
    public List<Tag> tags() {
        return tagRepository.findAll();
    }

    @GetMapping("/quotes")
    public String list(@RequestParam(defaultValue = "") String text,
                       @RequestParam(required = false) Long authorId,
                       @RequestParam(defaultValue = "newest") String sort,
                       @RequestParam(defaultValue = "0") int page,
                       Model model,
                       HttpSession session) {
        // 1. e njëjta metodë si API-ja, 5 për faqe
        Page<QuoteResponse> quotes = service.filter(text, authorId, sort, page, 5);

        // 2. filtrat prapë te faqja: për formën dhe për linqet
        model.addAttribute("text", text);
        model.addAttribute("authorId", authorId);
        model.addAttribute("sort", sort);

        // 1. lexo numrin nga session-i: null herën e parë
        Integer visits = (Integer) session.getAttribute("visits");
        if (visits == null) {
            visits = 0;
        }

        // 2. rrite dhe ruaje prapë në session
        visits = visits + 1;
        session.setAttribute("visits", visits); // inspect element tab cookie
        model.addAttribute("visits", visits); // ne html
        // "theme" e shton ThemeAdvice për çdo faqe

        model.addAttribute("quotes", quotes);
        return "quotes"; // templates/quotes.html
    }

    // GET /pages/quotes/1
    @GetMapping("/quotes/{id}")
    public String one(@PathVariable Long id, Model model) {
        model.addAttribute("quote", service.findById(id));
        return "quote"; // templates/quote.html
    }

    // E shfaq formen qe me i mush te dhenat user-i
    @GetMapping("/quotes/new")
    public String newForm(Model model) {
        // pa quoteId ne model => forma e di qe eshte "e re"
        model.addAttribute("quote", new QuoteRequest(null, null, new HashSet<>(), null));
        return "quote-form"; // templates/quote-form.html
    }

    @PostMapping("/quotes")
    public String create(@Valid @ModelAttribute("quote") QuoteRequest quote,
                         BindingResult result,
                         Authentication auth,
                         HttpSession session,
                         RedirectAttributes flash) {

        // @Valid i tregon qe me aktivizu validimin
        // Errorat mapohen ne BindingResult
        // nese ka errora kthehu prap te forma per me i pa gabimet
        if (result.hasErrors()) {
            return "quote-form";
        }

        service.create(quote, auth.getName());

        session.setAttribute("lastQuote", quote.text());

        flash.addFlashAttribute("message", "Thënia u shtua!");

        return "redirect:/pages/quotes"; // redirect te lista me i pa ndryshimet
    }

    @GetMapping("/quotes/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("quote", service.findForEdit(id));
        // QuoteRequest s'ka id, prandaj forma e merr vec
        model.addAttribute("quoteId", id);
        return "quote-form"; // templates/quote-form.html
    }

    @PostMapping("/quotes/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("quote") QuoteRequest quote,
                         BindingResult result,
                         Authentication auth,
                         Model model,
                         RedirectAttributes flash) {

        if (result.hasErrors()) {
            model.addAttribute("quoteId", id); // forma me gabime ka nevoje prape per id
            return "quote-form";
        }

        service.update(id, quote, auth.getName());

        flash.addFlashAttribute("message", "Thënia u ndryshua!");

        return "redirect:/pages/quotes"; // redirect te lista me i pa ndryshimet
    }

    @PostMapping("/quotes/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        service.delete(id);
        flash.addFlashAttribute("message", "Thënia u fshi!");
        return "redirect:/pages/quotes";
    }

    // GET /pages/theme?value=dark
    @GetMapping("/theme")
    public String theme(@RequestParam String value,
                        @RequestHeader(name = HttpHeaders.REFERER, required = false) String referer,
                        HttpServletResponse response) {
        // vetëm dy vlera: ResponseCookie s'pranon ";" apo hapësirë (500)
        if (!value.equals("light") && !value.equals("dark")) {
            value = "light";
        }
        // 1. cookie-i: emri, vlera, sa jeton
        ResponseCookie cookie = ResponseCookie.from("theme", value)
                .path("/")
                .maxAge(Duration.ofDays(30))
                .build();
        // 2. shkon te shfletuesi me Set-Cookie
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        // 3. kthehu te faqja ku ishe (toggle-i është te header-i i çdo faqeje),
        //    por vetëm brenda aplikacionit: Referer-i vjen nga klienti
        String base = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        if (referer != null && referer.startsWith(base + "/")) {
            String path = referer.substring(base.length());
            // "//evil.com" apo "/\evil.com": shfletuesi i lexon si faqe tjetër
            if (!path.startsWith("//") && !path.startsWith("/\\")) {
                return "redirect:" + path;
            }
        }
        return "redirect:/pages/quotes";
    }
}