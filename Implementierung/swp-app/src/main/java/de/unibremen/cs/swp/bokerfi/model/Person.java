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
@Entity // Macht die Klasse zur JPA-Entität
@Getter
@Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@RequiredArgsConstructor
@NoArgsConstructor(force = true) // JPA benötigt zwingend einen No-Args-Konstruktor
public class Person {

    @NonNull
    private String firstName;

    @NonNull
    private String lastName;

    /**
     * Die E-Mail dient als Primärschlüssel (Unique Identifier) in der Datenbank.
     */
    @Id // Kennzeichnet dieses Feld als Primärschlüssel
    @NonNull
    @EqualsAndHashCode.Include
    private String email;

    private String phoneNumber;

    private String rolle;
}