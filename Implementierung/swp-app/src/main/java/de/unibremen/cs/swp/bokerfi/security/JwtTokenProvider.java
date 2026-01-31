package de.unibremen.cs.swp.bokerfi.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import de.unibremen.cs.swp.bokerfi.config.JwtConfig;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

/**
 * JWT Token Provider
 * 
 * Utility-Klasse für JWT-Token-Generierung und -Validierung.
 */
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtConfig jwtConfig;

    /**
     * Generiert einen JWT-Token für einen Benutzer
     * 
     * @param email E-Mail des Benutzers
     * @param role  Rolle des Benutzers
     * @return JWT-Token als String
     */
    public String generateToken(String email, UserRole role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtConfig.getExpiration());

        return Jwts.builder()
                .subject(email)
                .claim("role", role.name())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extrahiert die E-Mail aus einem JWT-Token
     * 
     * @param token JWT-Token
     * @return E-Mail des Benutzers
     */
    public String getEmailFromToken(String token) {
        Claims claims = getClaims(token);
        return claims.getSubject();
    }

    /**
     * Extrahiert die Rolle aus einem JWT-Token
     * 
     * @param token JWT-Token
     * @return Rolle des Benutzers
     */
    public UserRole getRoleFromToken(String token) {
        Claims claims = getClaims(token);
        String role = claims.get("role", String.class);
        return UserRole.valueOf(role);
    }

    /**
     * Validiert einen JWT-Token
     * 
     * @param token JWT-Token
     * @return true wenn Token gültig ist, sonst false
     */
    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (Exception e) {
            // log.error("Invalid JWT token: {}", e.getMessage());
            System.err.println("Invalid JWT token: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Extrahiert Claims aus einem JWT-Token
     * 
     * @param token JWT-Token
     * @return Claims
     */
    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Generiert den Signing Key aus dem Secret
     * 
     * @return SecretKey
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes());
    }
}
