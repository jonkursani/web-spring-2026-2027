package dev.jonkursani.hello.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity // enable annotation based authorization
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 1. rregullat: kush sheh çka
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/error", "/login", "/register").permitAll()
                // shfletuesi i kërkon vetë (favicon; DevTools: /.well-known/...);
                // pa këtë, marrin 401 + Basic dhe shfaqet dritarja "Sign in"
                .requestMatchers("/favicon.ico", "/.well-known/**").permitAll()
                // AI: çdo thirrje e harxhon kufirin e çelësit; para GET "/api/**" permitAll
                .requestMatchers("/api/ask", "/api/quotes/*/explain",
                        "/api/quotes/*/tag-ideas",
                        "/api/quotes/*/translate").authenticated()
                .requestMatchers(HttpMethod.GET, "/pages/quotes", "/api/**").permitAll()
                // tema (cookie "theme"): edhe pa login, se lista e thënieve është publike
                .requestMatchers(HttpMethod.GET, "/pages/theme").permitAll()
                // 2. fshirja dhe /admin: vetëm ADMIN
                .requestMatchers(HttpMethod.POST, "/pages/quotes/*/delete").hasRole("ADMIN") // web browser-it
                .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN") // postman
                .requestMatchers("/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .anyRequest().authenticated());

        http.exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

        // 2. login me faqen tonë; pas login-it, te lista
        http.formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/pages/quotes"));

        // 1. dalja: session-i mbyllet, cookie-t fshihen
        http.logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .deleteCookies("JSESSIONID", "remember-me"));

        // 2. "Më mbaj mend": cookie që jeton 7 ditë
        http.rememberMe(remember -> remember
                .key("hello-remember-key")
                .tokenValiditySeconds(7 * 24 * 60 * 60));

        // 3. Postman: Basic Auth
        http.httpBasic(Customizer.withDefaults());
        // 4. REST-i thirret nga Postman, jo nga forma
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

//    @Bean
//    public UserDetailsService users() {
//        // 1. dy përdorues, vetëm në memorie
//        UserDetails arta = User.withUsername("arta")
//                .password("{noop}arta123")
//                .roles("USER")
//                .build();
//        UserDetails besi = User.withUsername("besi")
//                .password("{noop}besi123")
//                .roles("USER")
//                .build();
//        // 2. Spring Security i kërkon këtu
//        return new InMemoryUserDetailsManager(arta, besi);
//    }
}
