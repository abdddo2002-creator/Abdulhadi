package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Repräsentiert eine Person im Datenmodell des Systems.
 * Markiert als JPA-Entität für die Datenbankabbildung.
 */
@Entity
@jakarta.persistence.Table(name = "persons")
@Getter
@Setter
@ToString(callSuper = true)
@NoArgsConstructor(force = true)
public class Person extends DBEntity {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotNull
    @Email
    @Column(nullable = false, unique = true)
    private String email;

    private String phoneNumber;

    @NotBlank
    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.EMPLOYEE;

    /**
     * Für Activate/Deactivate Tests.
     * Default: true (User ist aktiv nach Erstellung).
     */
    @Column(nullable = false)
    private boolean active = true;

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}
