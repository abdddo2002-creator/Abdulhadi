package de.unibremen.cs.swp.bokerfi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

/**
 * JWT Configuration Properties
 * 
 * Konfiguration für JWT-Token-Generierung und -Validierung.
 */
@Configuration
@Getter
public class JwtConfig {

    /**
     * Secret Key für JWT-Signierung
     * Sollte in Produktion über Umgebungsvariable gesetzt werden
     */
    @Value("${jwt.secret:bokerfi-secret-key-change-this-in-production-to-something-very-secure-and-random}")
    private String secret;

    /**
     * Token-Gültigkeitsdauer in Millisekunden
     * Standard: 24 Stunden
     */
    @Value("${jwt.expiration:86400000}")
    private long expiration;
}
