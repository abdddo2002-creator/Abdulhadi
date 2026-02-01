package de.unibremen.cs.swp.bokerfi.config;

import de.unibremen.cs.swp.bokerfi.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        // Helper: akzeptiert sowohl "ADMIN" als auch "ROLE_ADMIN"
        private static String[] anyOfRole(String role) {
                return new String[] { role, "ROLE_" + role };
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .cors(cors -> cors.configurationSource(request -> {
                                        var config = new CorsConfiguration();
                                        config.setAllowedOriginPatterns(List.of("*"));
                                        config.setAllowedMethods(
                                                        List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                                        config.setAllowedHeaders(List.of("*"));
                                        config.setExposedHeaders(List.of("ETag", "Authorization", "Location"));
                                        config.setAllowCredentials(true);
                                        return config;
                                }))
                                .csrf(AbstractHttpConfigurer::disable)
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                                .authorizeHttpRequests(auth -> auth

                                                // Public
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                .requestMatchers("/", "/index.html", "/css/**", "/js/**",
                                                                "/favicon.ico")
                                                .permitAll()
                                                .requestMatchers("/v1/auth/**").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/v1/users").permitAll() // Registration
                                                .requestMatchers("/v1/health").permitAll()
                                                .requestMatchers("/error").permitAll()

                                                // Users: nur ADMIN
                                                .requestMatchers("/v1/users/**")
                                                .hasAnyAuthority(anyOfRole("ADMIN"))

                                                // Locations: nur ADMIN + MANAGER (auch GET by id!)
                                                .requestMatchers("/v1/locations/**")
                                                .hasAnyAuthority(
                                                                anyOfRole("ADMIN")[0], anyOfRole("ADMIN")[1],
                                                                anyOfRole("MANAGER")[0], anyOfRole("MANAGER")[1])

                                                // Asset Types: nur ADMIN + MANAGER
                                                .requestMatchers("/v1/assets/types/**")
                                                .hasAnyAuthority(
                                                                anyOfRole("ADMIN")[0], anyOfRole("ADMIN")[1],
                                                                anyOfRole("MANAGER")[0], anyOfRole("MANAGER")[1])

                                                // Assets: nur ADMIN + MANAGER
                                                .requestMatchers("/v1/assets/**")
                                                .hasAnyAuthority(
                                                                anyOfRole("ADMIN")[0], anyOfRole("ADMIN")[1],
                                                                anyOfRole("MANAGER")[0], anyOfRole("MANAGER")[1])

                                                // Facilities: nur ADMIN + MANAGER
                                                .requestMatchers("/v1/facilities/**")
                                                .hasAnyAuthority(
                                                                anyOfRole("ADMIN")[0], anyOfRole("ADMIN")[1],
                                                                anyOfRole("MANAGER")[0], anyOfRole("MANAGER")[1])

                                                // Reservations: wenn Suite das verlangt, oft authenticated (sonst enger
                                                // machen)
                                                .requestMatchers("/v1/reservations/**").authenticated()

                                                .anyRequest().authenticated());

                return http.build();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
}
