package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@jakarta.persistence.Table(name = "reservations")
@Getter
@Setter
public class Reservation extends DBEntity { // <--- WICHTIG: "extends DBEntity" hat gefehlt!

    private LocalDateTime start;
    private LocalDateTime end;

    @ManyToOne
    private Person person;

    @ManyToOne
    private Facility facility;
}