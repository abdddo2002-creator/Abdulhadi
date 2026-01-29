package de.unibremen.cs.swp.bokerfi.service.person;


import de.unibremen.cs.swp.bokerfi.dto.ReservationCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.ReservationDTO;
import de.unibremen.cs.swp.bokerfi.mapper.ReservationCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.ReservationMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.ReservationCreateService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationCreateServiceTest {

    // ========== Tests für validate() - Zeitformat-Parsing ==========

    @Test
    void create_shouldThrowException_whenStartTimeIsInvalidFormat() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        ReservationCreateDTO dto = new ReservationCreateDTO(
                "INVALID_FORMAT",
                "2026-01-22T08:45:00",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowException_whenEndTimeIsInvalidFormat() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T08:00:00",
                "INVALID_FORMAT",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(reservationRepository, never()).save(any());
    }

    // ========== Tests für validate() - Öffnungszeiten ==========

    @Test
    void create_shouldThrowException_whenStartTimeIsBeforeOpening() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        // Vor 08:00 Uhr
        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T07:30:00",
                "2026-01-22T08:15:00",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowException_whenEndTimeIsAfterClosing() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        // Nach 20:00 Uhr
        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T19:30:00",
                "2026-01-22T20:15:00",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(reservationRepository, never()).save(any());
    }

    // ========== Tests für validate() - Dauer ==========

    @Test
    void create_shouldThrowException_whenDurationIsNot45Minutes() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        // 60 Minuten statt 45
        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T08:00:00",
                "2026-01-22T09:00:00",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowException_whenDurationIsTooShort() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        // 30 Minuten statt 45
        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T08:00:00",
                "2026-01-22T08:30:00",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(reservationRepository, never()).save(any());
    }

    // ========== Tests für validate() - Konflikte ==========

    @Test
    void create_shouldThrowException_whenReservationConflictExists() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        LocalDateTime start = LocalDateTime.parse("2026-01-22T08:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-01-22T08:45:00");

        // Konflikt existiert
        when(reservationRepository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                2L, start, end)).thenReturn(true);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T08:00:00",
                "2026-01-22T08:45:00",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(reservationRepository, times(1))
                .existsByFacility_UuidAndEndGreaterThanAndStartLessThan(2L, start, end);
        verify(reservationRepository, never()).save(any());
    }

    // ========== Tests für validate() - Person/Facility nicht gefunden ==========

    @Test
    void create_shouldThrowException_whenPersonDoesNotExist() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        LocalDateTime start = LocalDateTime.parse("2026-01-22T08:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-01-22T08:45:00");

        when(reservationRepository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                2L, start, end)).thenReturn(false);
        when(personRepository.findByUuid(1L)).thenReturn(Optional.empty());

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T08:00:00",
                "2026-01-22T08:45:00",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(personRepository, times(1)).findByUuid(1L);
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowException_whenFacilityDoesNotExist() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Reservation reservation = new Reservation();
        when(createMapper.toEntity(any())).thenReturn(reservation);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");

        LocalDateTime start = LocalDateTime.parse("2026-01-22T08:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-01-22T08:45:00");

        when(reservationRepository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                2L, start, end)).thenReturn(false);
        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(facilityRepository.findByUuid(2L)).thenReturn(Optional.empty());

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T08:00:00",
                "2026-01-22T08:45:00",
                1L,
                2L
        );

        // Act + Assert
        assertThrows(BokerfiException.class, () -> service.create(dto));

        verify(createMapper, times(1)).toEntity(dto);
        verify(personRepository, times(1)).findByUuid(1L);
        verify(facilityRepository, times(1)).findByUuid(2L);
        verify(reservationRepository, never()).save(any());
    }

    // ========== Tests für erfolgreiche Erstellung ==========

    @Test
    void create_shouldCreateReservation_whenAllDataIsValid() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setRole(UserRole.USER);

        Facility facility = new Facility();
        facility.setUuid(2L);
        facility.setName("Conference Room A");

        Reservation reservation = new Reservation();

        Reservation savedReservation = new Reservation();
        savedReservation.setUuid(999L);
        savedReservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        savedReservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        savedReservation.setPerson(person);
        savedReservation.setFacility(facility);

        ReservationDTO responseDTO = new ReservationDTO(
                999L,
                "2026-01-22T08:00:00",
                "2026-01-22T08:45:00",
                1L,
                2L
        );

        LocalDateTime start = LocalDateTime.parse("2026-01-22T08:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-01-22T08:45:00");

        when(createMapper.toEntity(any())).thenReturn(reservation);
        when(reservationRepository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                2L, start, end)).thenReturn(false);
        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(facilityRepository.findByUuid(2L)).thenReturn(Optional.of(facility));
        when(reservationRepository.save(reservation)).thenReturn(savedReservation);
        when(responseMapper.toDto(savedReservation)).thenReturn(responseDTO);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T08:00:00",
                "2026-01-22T08:45:00",
                1L,
                2L
        );

        // Act
        ReservationDTO result = service.create(dto);

        // Assert
        assertNotNull(result);
        assertEquals(999L, result.uuid());
        assertEquals("2026-01-22T08:00:00", result.start());
        assertEquals("2026-01-22T08:45:00", result.end());
        assertEquals(1L, result.personUuid());
        assertEquals(2L, result.facilityUuid());

        verify(createMapper, times(1)).toEntity(dto);
        verify(reservationRepository, times(1))
                .existsByFacility_UuidAndEndGreaterThanAndStartLessThan(2L, start, end);
        verify(personRepository, times(1)).findByUuid(1L);
        verify(facilityRepository, times(1)).findByUuid(2L);
        verify(reservationRepository, times(1)).save(reservation);
        verify(responseMapper, times(1)).toDto(savedReservation);
    }

    // ========== Tests für Grenzfälle - Öffnungszeiten ==========

    @Test
    void create_shouldCreateReservation_atExactOpeningTime() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Person person = new Person();
        person.setUuid(1L);

        Facility facility = new Facility();
        facility.setUuid(2L);

        Reservation reservation = new Reservation();
        Reservation savedReservation = new Reservation();
        savedReservation.setUuid(999L);

        ReservationDTO responseDTO = new ReservationDTO(999L, "2026-01-22T08:00:00", "2026-01-22T08:45:00", 1L, 2L);

        LocalDateTime start = LocalDateTime.parse("2026-01-22T08:00:00");
        LocalDateTime end = LocalDateTime.parse("2026-01-22T08:45:00");

        when(createMapper.toEntity(any())).thenReturn(reservation);
        when(reservationRepository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                2L, start, end)).thenReturn(false);
        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(facilityRepository.findByUuid(2L)).thenReturn(Optional.of(facility));
        when(reservationRepository.save(reservation)).thenReturn(savedReservation);
        when(responseMapper.toDto(savedReservation)).thenReturn(responseDTO);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        // Exakt 08:00 - 08:45
        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T08:00:00",
                "2026-01-22T08:45:00",
                1L,
                2L
        );

        // Act
        ReservationDTO result = service.create(dto);

        // Assert
        assertNotNull(result);
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    void create_shouldCreateReservation_justBeforeClosingTime() {
        // Arrange
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        ReservationCreateMapper createMapper = mock(ReservationCreateMapper.class);
        ReservationMapper responseMapper = mock(ReservationMapper.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        FacilityRepository facilityRepository = mock(FacilityRepository.class);

        Person person = new Person();
        person.setUuid(1L);

        Facility facility = new Facility();
        facility.setUuid(2L);

        Reservation reservation = new Reservation();
        Reservation savedReservation = new Reservation();
        savedReservation.setUuid(999L);

        ReservationDTO responseDTO = new ReservationDTO(999L, "2026-01-22T19:15:00", "2026-01-22T20:00:00", 1L, 2L);

        LocalDateTime start = LocalDateTime.parse("2026-01-22T19:15:00");
        LocalDateTime end = LocalDateTime.parse("2026-01-22T20:00:00");

        when(createMapper.toEntity(any())).thenReturn(reservation);
        when(reservationRepository.existsByFacility_UuidAndEndGreaterThanAndStartLessThan(
                2L, start, end)).thenReturn(false);
        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(facilityRepository.findByUuid(2L)).thenReturn(Optional.of(facility));
        when(reservationRepository.save(reservation)).thenReturn(savedReservation);
        when(responseMapper.toDto(savedReservation)).thenReturn(responseDTO);

        ReservationCreateService service = new ReservationCreateService(
                reservationRepository, createMapper, responseMapper,
                personRepository, facilityRepository);

        // Endet exakt um 20:00
        ReservationCreateDTO dto = new ReservationCreateDTO(
                "2026-01-22T19:15:00",
                "2026-01-22T20:00:00",
                1L,
                2L
        );

        // Act
        ReservationDTO result = service.create(dto);

        // Assert
        assertNotNull(result);
        verify(reservationRepository, times(1)).save(reservation);
    }
}