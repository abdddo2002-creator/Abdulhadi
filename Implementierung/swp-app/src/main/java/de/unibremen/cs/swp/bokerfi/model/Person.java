package de.unibremen.cs.swp.bokerfi.model;

import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Repräsentiert eine Person im Datenmodell des Systems.
 */
@Getter
@Setter
@ToString
// 1. Wir bestimmen explizit, was "Gleichheit" bedeutet (wie oben im Bild)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
// 2. Erstellt einen Konstruktor für alle @NonNull Felder
@RequiredArgsConstructor
// 3. Optional: Nur falls Frameworks wie JPA/Hibernate zwingend einen leeren Konstruktor brauchen
@NoArgsConstructor(force = true)
public class Person {

    @NonNull
    private String firstName;

    @NonNull
    private String lastName;

    // Wir nehmen an, die E-Mail ist eindeutig -> nur sie wird für den Vergleich genutzt
    @NonNull
    @EqualsAndHashCode.Include
    private String email;

    private String phoneNumber;

    private String rolle;
}