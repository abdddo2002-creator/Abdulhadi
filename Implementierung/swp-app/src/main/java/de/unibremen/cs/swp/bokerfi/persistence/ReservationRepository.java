package de.unibremen.cs.swp.bokerfi.persistence;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // Prüft, ob (Entity.Ende > Request.Start) UND (Entity.Start < Request.Ende)
    // Das ist die Formel für Zeitüberlappungen.
    boolean existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
            Long facilityUuid,
            LocalDateTime start,
            LocalDateTime end);
}
