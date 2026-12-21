package com.example.lab5;

import java.time.Instant;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    @Order(1)
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        var csrf = new CookieCsrfTokenRepository();
        csrf.setCookieName("LAB5-XSRF-TOKEN");
        csrf.setCookiePath("/api");
        return http.securityMatcher("/api", "/api/**")
                .authorizeHttpRequests(requests -> requests
                        .anyRequest().hasAnyRole("USER", "MODERATOR", "CATEGORY_MANAGER"))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(config -> config.csrfTokenRepository(csrf))
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain securityFilterChain(HttpSecurity http, AppUserRepository users,
                                            LoginHistoryRepository logins) throws Exception {
        var redirect = new SavedRequestAwareAuthenticationSuccessHandler();
        return http.authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/styles.css").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.successHandler((request, response, authentication) -> {
                    AppUser user = users.findByUsername(authentication.getName()).orElseThrow();
                    logins.save(new LoginHistory(Instant.now(), user, request.getRemoteAddr()));
                    redirect.onAuthenticationSuccess(request, response, authentication);
                }))
                .build();
    }

    @Bean
    UserDetailsService userDetailsService(AppUserRepository users, PasswordEncoder encoder) {
        createUser(users, encoder, "user", "user-demo", "USER");
        createUser(users, encoder, "moderator", "moderator-demo", "MODERATOR");
        createUser(users, encoder, "category-manager", "category-demo", "CATEGORY_MANAGER");
        return username -> users.findByUsername(username)
                .map(user -> User.withUsername(user.getUsername())
                        .password(user.passwordHash()).roles(user.getRole()).build())
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private void createUser(AppUserRepository users, PasswordEncoder encoder,
                            String name, String password, String role) {
        if (users.findByUsername(name).isEmpty()) {
            users.save(new AppUser(name, name + "@example.test", encoder.encode(password), role));
        }
    }
}
