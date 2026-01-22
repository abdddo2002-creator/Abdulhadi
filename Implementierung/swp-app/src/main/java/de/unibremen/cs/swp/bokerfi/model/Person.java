package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Repräsentiert eine Person im Datenmodell des Systems.
 * Markiert als JPA-Entität für die Datenbankabbildung.
 */
@Entity
@Getter
@Setter
@ToString(callSuper = true) // Damit auch die IDs im Log erscheinen
@NoArgsConstructor(force = true)

public class Person extends DBEntity { // Erbt jetzt von DBEntity

    // Die @Id Annotation bei Email muss jetzt ENTFERNT werden!
    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotNull @Email
    private String email;

    private String phoneNumber;

    // WICHTIG: Das Passwort darf nicht leer sein
    @NotBlank
    private String passwordHash; // Wir speichern NICHT das Klartext-Passwort!

    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.USER; // Standard ist USER
}