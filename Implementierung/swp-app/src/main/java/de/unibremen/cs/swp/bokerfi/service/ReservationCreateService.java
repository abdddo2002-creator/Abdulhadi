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

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Service
public class ReservationCreateService
        extends BaseCreateService<Reservation, ReservationCreateDTO, ReservationDTO, ReservationRepository> {

    private final PersonRepository personRepository;
    private final FacilityRepository facilityRepository;

    public ReservationCreateService(ReservationRepository repository,
            ReservationCreateMapper createMapper,
            ReservationMapper responseMapper,
            PersonRepository personRepository,
            FacilityRepository facilityRepository) {
        super(repository, createMapper, responseMapper);
        this.personRepository = personRepository;
        this.facilityRepository = facilityRepository;
    }

    @Override
    protected Reservation beforeSave(Reservation entity) {
        // Neue UUID generieren
        entity.setUuid(Math.abs(UUID.randomUUID().getMostSignificantBits()));
        return entity;
    }

    @Override
    protected void validate(Reservation entity, ReservationCreateDTO createDto) {
        LocalDateTime start;
        LocalDateTime end;

        // 1. Manuelles Parsen (Sicher gegen Framework-Fehler)
        try {
            start = LocalDateTime.parse(createDto.start());
            end = LocalDateTime.parse(createDto.end());
        } catch (Exception e) {
            throw new BokerfiException(BokerfiErrorCode.RESERVATION_TIME_INVALID);
        }

        // 2. Regel: Öffnungszeiten 08:00 - 20:00
        LocalTime opening = LocalTime.of(8, 0);
        LocalTime closing = LocalTime.of(20, 0);

        if (start.toLocalTime().isBefore(opening) || end.toLocalTime().isAfter(closing)) {
            throw new BokerfiException(BokerfiErrorCode.RESERVATION_TIME_INVALID);
        }

        // 3. Regel: Exakt 45 Minuten
        long durationMinutes = Duration.between(start, end).toMinutes();
        if (durationMinutes != 45) {
            throw new BokerfiException(BokerfiErrorCode.RESERVATION_TIME_INVALID);
        }

        // 4. Regel: Datenbank-Konflikte
        boolean conflict = repository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                createDto.facilityUuid(), start, end);

        if (conflict) {
            throw new BokerfiException(BokerfiErrorCode.RESERVATION_CONFLICT);
        }

        // 5. Verknüpfungen laden (uuid ODER id)
        Person person = personRepository.findByUuid(createDto.personUuid())
                .orElseGet(() -> personRepository.findById(createDto.personUuid()).orElse(null));
        if (person == null)
            throw new BokerfiException(BokerfiErrorCode.PERSON_DOES_NOT_EXIST);

        Facility facility = facilityRepository.findByUuid(createDto.facilityUuid())
                .orElseGet(() -> facilityRepository.findById(createDto.facilityUuid()).orElse(null));
        if (facility == null)
            throw new BokerfiException(BokerfiErrorCode.FACILITY_DOES_NOT_EXIST);

        // 6. Alles in die Entity schreiben
        entity.setStart(start);
        entity.setEnd(end);
        entity.setPerson(person);
        entity.setFacility(facility);
    }
}