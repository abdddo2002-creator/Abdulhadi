package de.unibremen.cs.swp.bokerfi.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "dbentity_seq")
    @SequenceGenerator(name = "dbentity_seq", allocationSize = 50)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long uuid;

    // NEU: LocalDateTime statt String timeSlot
    @Column(nullable = false)
    private LocalDateTime start;

    @Column(nullable = false)
    private LocalDateTime end;

    @ManyToOne
    private Person person;

    @ManyToOne
    private Facility facility;
}
