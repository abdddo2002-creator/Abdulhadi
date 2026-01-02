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

import java.util.Optional;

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
        // 1. Umwandlung DTO -> Entity (Referenzen für Person/Raum sind hier noch null)
        final Reservation reservation = createMapper.toEntity(dto);

        // 2. Suchen der verknüpften Entitäten via UUID
        final Optional<Person> optPerson = personRepository.findByUuid(dto.personUuid());
        final Optional<Facility> optFacility = facilityRepository.findByUuid(dto.facilityUuid());

        // 3. Prüfen, ob beide existieren und Referenzen setzen
        if (optPerson.isPresent() && optFacility.isPresent()) {
            reservation.setPerson(optPerson.get());
            reservation.setFacility(optFacility.get());
        } else {
            // Falls Person oder Raum nicht gefunden wurden -> Exception
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }

        // 4. Speichern und Rückgabe
        final Reservation savedReservation = reservationRepository.save(reservation);
        return responseMapper.toDto(savedReservation);
    }
}
