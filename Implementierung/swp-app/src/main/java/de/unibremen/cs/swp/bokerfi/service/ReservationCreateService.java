package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.ReservationCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.ReservationDTO;
import de.unibremen.cs.swp.bokerfi.mapper.ReservationCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.ReservationMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseCreateService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ReservationCreateService extends BaseCreateService<Reservation, ReservationCreateDTO, ReservationDTO, ReservationRepository> {

    // Zusätzliche Repositories, die wir zum Verknüpfen brauchen
    private final PersonRepository personRepository;
    private final FacilityRepository facilityRepository;

    public ReservationCreateService(ReservationRepository repository,
                                    ReservationCreateMapper createMapper,
                                    ReservationMapper responseMapper,
                                    PersonRepository personRepository,
                                    FacilityRepository facilityRepository) {
        // Basis-Komponenten an die Elternklasse weitergeben
        super(repository, createMapper, responseMapper);
        this.personRepository = personRepository;
        this.facilityRepository = facilityRepository;
    }

    /**
     * HOOK 1: UUID generieren
     * Wird VOR der Validierung und dem Speichern aufgerufen.
     */
    @Override
    protected Reservation beforeSave(Reservation entity) {
        // UUID generieren (Math.abs für positive Longs, wie im alten Code)
        entity.setUuid(Math.abs(UUID.randomUUID().getMostSignificantBits()));
        return entity;
    }

    /**
     * HOOK 2: Validierung & Verknüpfung
     * Hier prüfen wir Zeiten, Konflikte und laden Person/Raum aus der DB.
     */
    @Override
    protected void validate(Reservation entity, ReservationCreateDTO createDto) {

        // 1. Start/Ende prüfen
        if (createDto.start().isAfter(createDto.end())) {
            throw new BokerfiException(BokerfiErrorCode.RESERVATION_TIME_INVALID);
        }

        // 2. Konfliktprüfung im Repository
        boolean conflictExists = repository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                createDto.facilityUuid(),
                createDto.start(),
                createDto.end()
        );

        if (conflictExists) {
            throw new BokerfiException(BokerfiErrorCode.RESERVATION_CONFLICT);
        }

        // 3. Person und Facility laden und setzen
        // (Wir machen das hier, weil wir Zugriff auf das DTO mit den UUIDs brauchen)
        Person person = personRepository.findByUuid(createDto.personUuid())
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.PERSON_DOES_NOT_EXIST));

        Facility facility = facilityRepository.findByUuid(createDto.facilityUuid())
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.FACILITY_DOES_NOT_EXIST));

        // Die geladenen Objekte in die Reservierung setzen
        entity.setPerson(person);
        entity.setFacility(facility);
    }
}