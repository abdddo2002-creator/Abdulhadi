package de.unibremen.cs.swp.bokerfi.model;

import java.util.Objects;

/**
 * Repräsentiert eine Person im Datenmodell des Systems.
 * <p>
 * Diese Klasse dient als einfache Datenstruktur und enthält grundlegende
 * Informationen über eine Person. Aktuell werden keine Methoden wie
 * Getter, Setter oder equals()/hashCode() implementiert.
 * </p>
 *
 * @author Abdulhadi
 * @version 2025-12-2
 */
public class Person {

    /** Der Vorname der Person. */
    private String firstName;

    /** Der Nachname der Person. */
    private String lastName;

    /** Die E-Mail-Adresse der Person. */
    private String email;

    /** Eine optionale Telefonnummer. */

    private String phoneNumber;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(firstName, person.firstName) && Objects.equals(lastName, person.lastName) && Objects.equals(email, person.email) && Objects.equals(phoneNumber, person.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, email, phoneNumber);
    }

    /**
     * Standardkonstruktor.
     * <p>
     * Wird automatisch vom Compiler generiert, daher ist keine explizite
     * Implementierung notwendig.
     * </p>
     */
    public Person() {

    }

}
