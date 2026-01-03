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
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class ReservationCreateService {

    private final ReservationRepository reservationRepository;
    private final PersonRepository personRepository;
    private final FacilityRepository facilityRepository;
    private final ReservationCreateMapper createMapper;
    private final ReservationMapper responseMapper;

    public ReservationCreateService(
            ReservationRepository reservationRepository,
            PersonRepository personRepository,
            FacilityRepository facilityRepository,
            ReservationCreateMapper createMapper,
            ReservationMapper responseMapper) {

        this.reservationRepository = reservationRepository;
        this.personRepository = personRepository;
        this.facilityRepository = facilityRepository;
        this.createMapper = createMapper;
        this.responseMapper = responseMapper;
    }

    @Transactional
    public ReservationDTO createReservation(final ReservationCreateDTO dto) {
        // 1. Validierung
        if (dto.start().isAfter(dto.end())) {
            throw new BokerfiException(BokerfiErrorCode.RESERVATION_TIME_INVALID);
        }

        // 2. Konfliktprüfung
        boolean conflictExists = reservationRepository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                dto.facilityUuid(),
                dto.start(),
                dto.end()
        );

        if (conflictExists) {
            throw new BokerfiException(BokerfiErrorCode.RESERVATION_CONFLICT);
        }

        // 3. Mapping
        final Reservation reservation = createMapper.toEntity(dto);

        // --- HIER IST DER FIX ---
        // Wir müssen eine UUID generieren, da sie nicht im DTO steht und die DB sie verlangt.
        // Da dein Typ 'Long' ist, nehmen wir hier einen positiven 64-Bit Zufallswert.
        reservation.setUuid(Math.abs(UUID.randomUUID().getMostSignificantBits()));
        // ------------------------

        // Referenzen holen
        final Optional<Person> optPerson = personRepository.findByUuid(dto.personUuid());
        final Optional<Facility> optFacility = facilityRepository.findByUuid(dto.facilityUuid());

        if (optPerson.isEmpty()) {
            throw new BokerfiException(BokerfiErrorCode.PERSON_DOES_NOT_EXIST);
        }
        if (optFacility.isEmpty()) {
            throw new BokerfiException(BokerfiErrorCode.FACILITY_DOES_NOT_EXIST);
        }

        reservation.setPerson(optPerson.get());
        reservation.setFacility(optFacility.get());

        // 4. Speichern
        final Reservation savedReservation = reservationRepository.save(reservation);
        return responseMapper.toDto(savedReservation);
    }
}