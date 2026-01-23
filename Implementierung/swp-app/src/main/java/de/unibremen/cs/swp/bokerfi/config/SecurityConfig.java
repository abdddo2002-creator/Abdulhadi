package de.unibremen.cs.swp.bokerfi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. CORS Konfiguration: Hier erlauben wir dem Browser alles Nötige
                .cors(cors -> cors.configurationSource(request -> {
                    var config = new CorsConfiguration();

                    // Erlaubt Anfragen von überall (z.B. localhost:63342 oder localhost:8080)
                    config.setAllowedOriginPatterns(List.of("*"));

                    // Erlaubt alle HTTP-Methoden (GET, POST, PATCH, DELETE...)
                    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

                    // Erlaubt alle Header (Content-Type, Authorization...)
                    config.setAllowedHeaders(List.of("*"));

                    // WICHTIG: Das hier erlaubt dem Frontend-JavaScript, den "ETag"-Header zu lesen!
                    // Ohne diese Zeile blockiert der Browser den Zugriff -> Fehler im Frontend.
                    config.setExposedHeaders(List.of("ETag"));

                    return config;
                }))
                // 2. CSRF ausschalten (vereinfacht die Entwicklung)
                .csrf(AbstractHttpConfigurer::disable)
                // 3. Alle Seiten ohne Login erreichbar machen (Login prüfen wir manuell im Service)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}