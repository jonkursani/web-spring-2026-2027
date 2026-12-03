package dev.jonkursani.hello.page;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ModelAttribute;

// Për çdo faqe: "theme" në model, nga cookie-i që e vendos GET /pages/theme.
// layout.html e lexon dhe vendos class="theme-dark" ose "theme-light" te <html>.
@ControllerAdvice
public class ThemeAdvice {

    @ModelAttribute("theme")
    public String theme(@CookieValue(name = "theme", defaultValue = "light") String theme) {
        // cookie-n e ndryshon klienti (s15): çdo vlerë tjetër bëhet "light"
        return theme.equals("dark") ? "dark" : "light";
    }
}
