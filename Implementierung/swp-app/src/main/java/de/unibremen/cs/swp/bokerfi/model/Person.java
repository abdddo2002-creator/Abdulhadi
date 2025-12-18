package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
@RequiredArgsConstructor
public class Person extends DBEntity { // Erbt jetzt von DBEntity

    // Die @Id Annotation bei Email muss jetzt ENTFERNT werden!
    @NonNull
    private String firstName;

    @NonNull
    private String lastName;

    @NonNull
    // E-Mail ist jetzt nur noch ein normales Feld, kein Primärschlüssel mehr
    private String email;

    private String phoneNumber;
    private String rolle;
}