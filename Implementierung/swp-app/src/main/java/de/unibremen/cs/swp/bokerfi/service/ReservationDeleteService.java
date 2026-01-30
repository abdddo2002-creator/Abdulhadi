package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class ReservationDeleteService extends BaseDeleteService<Reservation, ReservationRepository> {

    private final PersonRepository personRepository;

    public ReservationDeleteService(ReservationRepository repository, PersonRepository personRepository) {
        super(repository);
        this.personRepository = personRepository;
    }

    @Transactional
    public void delete(Long reservationUuid, Long userUuid) {
        if (userUuid == null) {
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }

        Person user = personRepository.findByUuid(userUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ACCESS_DENIED));

        // Wir laden die Reservation hier manuell, um den Besitzer zu prüfen
        Reservation reservation = repository.findByUuid(reservationUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        // Prüfen: Gehört die Reservation dem User ODER ist der User ein Admin?
        boolean isOwner = reservation.getPerson() != null && reservation.getPerson().getUuid().equals(userUuid);
        boolean isAdmin = user.getRole() == UserRole.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }

        // Wenn erlaubt, löschen via Super-Methode (die lädt die Entity zwar nochmal,
        // aber das ist ok)
        super.delete(reservationUuid);
    }
}