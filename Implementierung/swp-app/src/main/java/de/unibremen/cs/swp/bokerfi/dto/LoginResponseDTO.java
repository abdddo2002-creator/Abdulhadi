package de.unibremen.cs.swp.bokerfi.dto;

/**
 * Login Response DTO
 * 
 * Response nach erfolgreichem Login mit JWT-Token.
 */
public record LoginResponseDTO(
                String token,
                String email,
                String role) {
}
