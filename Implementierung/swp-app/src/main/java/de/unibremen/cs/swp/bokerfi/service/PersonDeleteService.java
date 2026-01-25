package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonDeleteService extends BaseDeleteService<Person, PersonRepository> {

    private final ReservationRepository reservationRepository;

    public PersonDeleteService(PersonRepository repository, ReservationRepository reservationRepository) {
        super(repository);
        this.reservationRepository = reservationRepository;
    }

    /**
     * Löschen mit optionalem Admin-Check:
     * - Wenn adminUuid NULL ist: User löscht sich selbst (oder Frontend sendet nichts)
     * - Wenn adminUuid gesetzt ist: Admin löscht jemand anderen (optional)
     */
    @Transactional
    public void delete(Long uuid, Long adminUuid) {
        if (uuid == null) {
            throw new BokerfiException(BokerfiErrorCode.INVALID_REQUEST);
        }

        // OPTIONAL: Admin-Check (wenn du das wirklich brauchst)
        // Wenn du keine Rechte prüfen willst, kannst du den Block komplett entfernen.
        if (adminUuid != null) {
            Person admin = repository.findByUuid(adminUuid)
                    .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ACCESS_DENIED));

            if (admin.getRole() != UserRole.ADMIN) {
                throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
            }
        }

        // ruft die BaseDeleteService.delete(long uuid) auf
        super.delete(uuid);
    }

    @Override
    @Transactional
    protected void preDelete(Person personToDelete) {
        // 1) Letzten Admin schützen
        if (personToDelete.getRole() == UserRole.ADMIN) {
            long adminCount = repository.findAll().stream()
                    .filter(p -> p.getRole() == UserRole.ADMIN)
                    .count();
            if (adminCount <= 1) {
                throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
            }
        }

        // 2) Reservierungen der Person vorher löschen (FK-Problem vermeiden)
        // ✅ Besser als findAll().stream(): Repository-Methode (siehe Hinweis unten)
        List<Reservation> userReservations = reservationRepository.findAll().stream()
                .filter(r -> r.getPerson() != null && r.getPerson().getUuid().equals(personToDelete.getUuid()))
                .toList();

        if (!userReservations.isEmpty()) {
            reservationRepository.deleteAll(userReservations);
            reservationRepository.flush();
        }
    }
}
