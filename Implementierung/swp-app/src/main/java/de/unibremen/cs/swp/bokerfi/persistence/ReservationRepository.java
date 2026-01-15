package de.unibremen.cs.swp.bokerfi.persistence;

import de.unibremen.cs.swp.bokerfi.model.Reservation;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ReservationRepository extends BaseRepository<Reservation> {

    // Diese komplexe Abfrage bleibt erhalten für die Konfliktprüfung
    boolean existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
            Long facilityUuid,
            LocalDateTime start,
            LocalDateTime end);
}