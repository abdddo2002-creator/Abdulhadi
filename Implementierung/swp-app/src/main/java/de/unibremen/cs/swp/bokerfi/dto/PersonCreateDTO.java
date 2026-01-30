package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;

/**
 * DTO für das Anlegen einer neuen Person.
 * Enthält nur die notwendigen Nutzdaten.
 */
public record PersonCreateDTO(
                @NotBlank String firstName,
                @NotBlank String lastName,
                @NotNull @Email String email,
                @NotBlank String password, // Hier kommt das Klartext-Passwort vom Frontend
                String role) {
}
