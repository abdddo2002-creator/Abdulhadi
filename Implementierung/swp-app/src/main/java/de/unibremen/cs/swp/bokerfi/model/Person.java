package de.unibremen.cs.swp.bokerfi.model;

import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

/**
 * Repräsentiert eine Person im Datenmodell des Systems.
 */
@Getter
@Setter
@EqualsAndHashCode
public class Person {

    @NonNull
    private String firstName;

    @NonNull
    private String lastName;

    @NonNull
    private String email;

    private String phoneNumber;

    private String rolle;

    public Person() {
    }
}

