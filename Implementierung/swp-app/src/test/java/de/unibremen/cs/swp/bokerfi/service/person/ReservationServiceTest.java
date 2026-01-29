package de.unibremen.cs.swp.bokerfi.service.person;



import de.unibremen.cs.swp.bokerfi.dto.ReservationDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.ReservationMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.ReservationService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationServiceTest {

    // ========== Tests für findAll() (von BaseService geerbt) ==========

    @Test
    void findAll_shouldReturnEmptyList_whenNoReservationsExist() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        when(repository.findAll()).thenReturn(List.of());
        when(mapper.toDtoList(anyList())).thenReturn(List.of());

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        List<ReservationDTO> result = service.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toDtoList(anyList());
    }

    @Test
    void findAll_shouldReturnAllReservations_whenReservationsExist() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        Person person1 = new Person();
        person1.setUuid(10L);
        person1.setFirstName("John");
        person1.setLastName("Doe");

        Person person2 = new Person();
        person2.setUuid(20L);
        person2.setFirstName("Jane");
        person2.setLastName("Smith");

        Facility facility1 = new Facility();
        facility1.setUuid(100L);
        facility1.setName("Conference Room A");

        Facility facility2 = new Facility();
        facility2.setUuid(200L);
        facility2.setName("Conference Room B");

        Reservation reservation1 = new Reservation();
        reservation1.setUuid(1L);
        reservation1.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation1.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        reservation1.setPerson(person1);
        reservation1.setFacility(facility1);

        Reservation reservation2 = new Reservation();
        reservation2.setUuid(2L);
        reservation2.setStart(LocalDateTime.parse("2026-01-22T10:00:00"));
        reservation2.setEnd(LocalDateTime.parse("2026-01-22T10:45:00"));
        reservation2.setPerson(person2);
        reservation2.setFacility(facility2);

        List<Reservation> reservations = Arrays.asList(reservation1, reservation2);

        ReservationDTO dto1 = new ReservationDTO(1L, "2026-01-22T08:00:00", "2026-01-22T08:45:00", 10L, 100L);
        ReservationDTO dto2 = new ReservationDTO(2L, "2026-01-22T10:00:00", "2026-01-22T10:45:00", 20L, 200L);
        List<ReservationDTO> dtos = Arrays.asList(dto1, dto2);

        when(repository.findAll()).thenReturn(reservations);
        when(mapper.toDtoList(reservations)).thenReturn(dtos);

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        List<ReservationDTO> result = service.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).uuid());
        assertEquals("2026-01-22T08:00:00", result.get(0).start());
        assertEquals(2L, result.get(1).uuid());
        assertEquals("2026-01-22T10:00:00", result.get(1).start());

        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toDtoList(reservations);
    }

    // ========== Tests für findByUuid() (von BaseService geerbt) ==========

    @Test
    void findByUuid_shouldThrowException_whenReservationDoesNotExist() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        ReservationService service = new ReservationService(repository, mapper);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.findByUuid(1L));

        verify(repository, times(1)).findByUuid(1L);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByUuid_shouldReturnVersionedDTO_whenReservationExists() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        Person person = new Person();
        person.setUuid(10L);
        person.setFirstName("John");
        person.setLastName("Doe");

        Facility facility = new Facility();
        facility.setUuid(100L);
        facility.setName("Conference Room A");

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        reservation.setPerson(person);
        reservation.setFacility(facility);
        reservation.setVersion(3L);

        ReservationDTO dto = new ReservationDTO(1L, "2026-01-22T08:00:00", "2026-01-22T08:45:00", 10L, 100L);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));
        when(mapper.toDto(reservation)).thenReturn(dto);

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        VersionedDTO<ReservationDTO> result = service.findByUuid(1L);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getDto());
        assertEquals(1L, result.getDto().uuid());
        assertEquals("2026-01-22T08:00:00", result.getDto().start());
        assertEquals("2026-01-22T08:45:00", result.getDto().end());
        assertEquals(10L, result.getDto().personUuid());
        assertEquals(100L, result.getDto().facilityUuid());
        assertEquals(3L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(mapper, times(1)).toDto(reservation);
    }

    @Test
    void findByUuid_shouldReturnVersionedDTO_withNullVersion_whenVersionIsNull() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        reservation.setVersion(null); // Keine Version gesetzt

        ReservationDTO dto = new ReservationDTO(1L, "2026-01-22T08:00:00", "2026-01-22T08:45:00", 10L, 100L);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));
        when(mapper.toDto(reservation)).thenReturn(dto);

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        VersionedDTO<ReservationDTO> result = service.findByUuid(1L);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getDto());
        assertNull(result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(mapper, times(1)).toDto(reservation);
    }

    // ========== Tests für delete() (von BaseService geerbt) ==========

    @Test
    void delete_shouldDoNothing_whenReservationDoesNotExist() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, never()).delete(any());
    }

    @Test
    void delete_shouldDeleteReservation_whenReservationExists() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(reservation);
    }

    // ========== Tests für verschiedene Reservations-Szenarien ==========

    @Test
    void findAll_shouldReturnReservationsWithDifferentTimeSlots() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        Reservation morningReservation = new Reservation();
        morningReservation.setUuid(1L);
        morningReservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        morningReservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));

        Reservation afternoonReservation = new Reservation();
        afternoonReservation.setUuid(2L);
        afternoonReservation.setStart(LocalDateTime.parse("2026-01-22T14:00:00"));
        afternoonReservation.setEnd(LocalDateTime.parse("2026-01-22T14:45:00"));

        Reservation eveningReservation = new Reservation();
        eveningReservation.setUuid(3L);
        eveningReservation.setStart(LocalDateTime.parse("2026-01-22T19:00:00"));
        eveningReservation.setEnd(LocalDateTime.parse("2026-01-22T19:45:00"));

        List<Reservation> reservations = Arrays.asList(
                morningReservation, afternoonReservation, eveningReservation);

        ReservationDTO dto1 = new ReservationDTO(1L, "2026-01-22T08:00:00", "2026-01-22T08:45:00", 10L, 100L);
        ReservationDTO dto2 = new ReservationDTO(2L, "2026-01-22T14:00:00", "2026-01-22T14:45:00", 10L, 100L);
        ReservationDTO dto3 = new ReservationDTO(3L, "2026-01-22T19:00:00", "2026-01-22T19:45:00", 10L, 100L);
        List<ReservationDTO> dtos = Arrays.asList(dto1, dto2, dto3);

        when(repository.findAll()).thenReturn(reservations);
        when(mapper.toDtoList(reservations)).thenReturn(dtos);

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        List<ReservationDTO> result = service.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("2026-01-22T08:00:00", result.get(0).start());
        assertEquals("2026-01-22T14:00:00", result.get(1).start());
        assertEquals("2026-01-22T19:00:00", result.get(2).start());

        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toDtoList(reservations);
    }

    @Test
    void findByUuid_shouldHandleReservationWithoutPerson() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        Facility facility = new Facility();
        facility.setUuid(100L);
        facility.setName("Conference Room A");

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        reservation.setPerson(null); // Keine Person
        reservation.setFacility(facility);
        reservation.setVersion(1L);

        ReservationDTO dto = new ReservationDTO(1L, "2026-01-22T08:00:00", "2026-01-22T08:45:00", null, 100L);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));
        when(mapper.toDto(reservation)).thenReturn(dto);

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        VersionedDTO<ReservationDTO> result = service.findByUuid(1L);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getDto());
        assertNull(result.getDto().personUuid());
        assertEquals(100L, result.getDto().facilityUuid());
        assertEquals(1L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(mapper, times(1)).toDto(reservation);
    }

    @Test
    void findByUuid_shouldHandleReservationWithoutFacility() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        Person person = new Person();
        person.setUuid(10L);
        person.setFirstName("John");
        person.setLastName("Doe");

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        reservation.setPerson(person);
        reservation.setFacility(null); // Keine Facility
        reservation.setVersion(1L);

        ReservationDTO dto = new ReservationDTO(1L, "2026-01-22T08:00:00", "2026-01-22T08:45:00", 10L, null);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));
        when(mapper.toDto(reservation)).thenReturn(dto);

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        VersionedDTO<ReservationDTO> result = service.findByUuid(1L);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getDto());
        assertEquals(10L, result.getDto().personUuid());
        assertNull(result.getDto().facilityUuid());
        assertEquals(1L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(mapper, times(1)).toDto(reservation);
    }

    @Test
    void findAll_shouldHandleMixOfUsersAndFacilities() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);
        ReservationMapper mapper = mock(ReservationMapper.class);

        Person user = new Person();
        user.setUuid(10L);
        user.setRole(UserRole.USER);

        Person admin = new Person();
        admin.setUuid(20L);
        admin.setRole(UserRole.ADMIN);

        Facility room1 = new Facility();
        room1.setUuid(100L);

        Facility room2 = new Facility();
        room2.setUuid(200L);

        Reservation res1 = new Reservation();
        res1.setUuid(1L);
        res1.setPerson(user);
        res1.setFacility(room1);

        Reservation res2 = new Reservation();
        res2.setUuid(2L);
        res2.setPerson(admin);
        res2.setFacility(room2);

        List<Reservation> reservations = Arrays.asList(res1, res2);

        ReservationDTO dto1 = new ReservationDTO(1L, "2026-01-22T08:00:00", "2026-01-22T08:45:00", 10L, 100L);
        ReservationDTO dto2 = new ReservationDTO(2L, "2026-01-22T10:00:00", "2026-01-22T10:45:00", 20L, 200L);
        List<ReservationDTO> dtos = Arrays.asList(dto1, dto2);

        when(repository.findAll()).thenReturn(reservations);
        when(mapper.toDtoList(reservations)).thenReturn(dtos);

        ReservationService service = new ReservationService(repository, mapper);

        // Act
        List<ReservationDTO> result = service.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(10L, result.get(0).personUuid());
        assertEquals(100L, result.get(0).facilityUuid());
        assertEquals(20L, result.get(1).personUuid());
        assertEquals(200L, result.get(1).facilityUuid());

        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toDtoList(reservations);
    }
}
