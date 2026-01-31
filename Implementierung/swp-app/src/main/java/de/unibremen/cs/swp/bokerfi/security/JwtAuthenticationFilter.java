package de.unibremen.cs.swp.bokerfi.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import de.unibremen.cs.swp.bokerfi.model.UserRole;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * JWT Authentication Filter
 * 
 * Filter der JWT-Tokens aus dem Authorization-Header extrahiert und validiert.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Token aus Authorization-Header extrahieren
        String token = extractTokenFromRequest(request);

        if (token != null) {
            System.out.println("Processing JWT Token: " + token.substring(0, Math.min(token.length(), 10)) + "...");
        } else {
            System.out.println("No JWT Token found in request");
        }

        // Wenn Token vorhanden und gültig ist, SecurityContext setzen
        if (token != null && jwtTokenProvider.validateToken(token)) {
            System.out.println("JWT Token valid.");
            String email = jwtTokenProvider.getEmailFromToken(token);
            UserRole role = jwtTokenProvider.getRoleFromToken(token);

            // Authority für Spring Security erstellen
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));

            // Authentication-Objekt erstellen
            var authentication = new UsernamePasswordAuthenticationToken(email, null, authorities);

            // SecurityContext setzen
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // Filter-Chain fortsetzen
        filterChain.doFilter(request, response);
    }

    /**
     * Extrahiert JWT-Token aus dem Authorization-Header
     * 
     * @param request HTTP-Request
     * @return Token oder null
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }
}
