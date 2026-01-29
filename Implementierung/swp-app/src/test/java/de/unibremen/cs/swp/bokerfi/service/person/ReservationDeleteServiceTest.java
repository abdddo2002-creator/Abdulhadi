package de.unibremen.cs.swp.bokerfi.service.person;



import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.ReservationDeleteService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ReservationDeleteServiceTest {

    // ========== Tests für delete() - von BaseDeleteService ==========

    @Test
    void delete_shouldThrowException_whenReservationDoesNotExist() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        ReservationDeleteService service = new ReservationDeleteService(repository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L));

        verify(repository, times(1)).findByUuid(1L);
        verify(repository, never()).delete(any());
        verify(repository, never()).flush();
    }

    @Test
    void delete_shouldDeleteReservation_whenReservationExists() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);

        Person person = new Person();
        person.setUuid(10L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setRole(UserRole.USER);

        Facility facility = new Facility();
        facility.setUuid(20L);
        facility.setName("Conference Room A");

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        reservation.setPerson(person);
        reservation.setFacility(facility);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));

        ReservationDeleteService service = new ReservationDeleteService(repository);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(reservation);
        verify(repository, times(1)).flush();
    }

    @Test
    void delete_shouldDeleteReservation_whenReservationHasNoPerson() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);

        Facility facility = new Facility();
        facility.setUuid(20L);
        facility.setName("Conference Room A");

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        reservation.setPerson(null); // Keine Person zugewiesen
        reservation.setFacility(facility);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));

        ReservationDeleteService service = new ReservationDeleteService(repository);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(reservation);
        verify(repository, times(1)).flush();
    }

    @Test
    void delete_shouldDeleteReservation_whenReservationHasNoFacility() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);

        Person person = new Person();
        person.setUuid(10L);
        person.setFirstName("John");
        person.setLastName("Doe");

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setStart(LocalDateTime.parse("2026-01-22T08:00:00"));
        reservation.setEnd(LocalDateTime.parse("2026-01-22T08:45:00"));
        reservation.setPerson(person);
        reservation.setFacility(null); // Keine Facility zugewiesen

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));

        ReservationDeleteService service = new ReservationDeleteService(repository);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(reservation);
        verify(repository, times(1)).flush();
    }

    @Test
    void delete_shouldDeleteMultipleReservations_independently() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);

        Reservation reservation1 = new Reservation();
        reservation1.setUuid(1L);

        Reservation reservation2 = new Reservation();
        reservation2.setUuid(2L);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation1));
        when(repository.findByUuid(2L)).thenReturn(Optional.of(reservation2));

        ReservationDeleteService service = new ReservationDeleteService(repository);

        // Act
        service.delete(1L);
        service.delete(2L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).findByUuid(2L);
        verify(repository, times(1)).delete(reservation1);
        verify(repository, times(1)).delete(reservation2);
        verify(repository, times(2)).flush();
    }

    @Test
    void delete_shouldDeletePastReservation() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);

        Reservation pastReservation = new Reservation();
        pastReservation.setUuid(1L);
        pastReservation.setStart(LocalDateTime.parse("2020-01-01T08:00:00"));
        pastReservation.setEnd(LocalDateTime.parse("2020-01-01T08:45:00"));

        when(repository.findByUuid(1L)).thenReturn(Optional.of(pastReservation));

        ReservationDeleteService service = new ReservationDeleteService(repository);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(pastReservation);
        verify(repository, times(1)).flush();
    }

    @Test
    void delete_shouldDeleteFutureReservation() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);

        Reservation futureReservation = new Reservation();
        futureReservation.setUuid(1L);
        futureReservation.setStart(LocalDateTime.parse("2030-12-31T19:00:00"));
        futureReservation.setEnd(LocalDateTime.parse("2030-12-31T19:45:00"));

        when(repository.findByUuid(1L)).thenReturn(Optional.of(futureReservation));

        ReservationDeleteService service = new ReservationDeleteService(repository);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(futureReservation);
        verify(repository, times(1)).flush();
    }

    @Test
    void delete_shouldHandleReservationWithVersion() {
        // Arrange
        ReservationRepository repository = mock(ReservationRepository.class);

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setVersion(5L); // Hat eine Version

        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));

        ReservationDeleteService service = new ReservationDeleteService(repository);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(reservation);
        verify(repository, times(1)).flush();
    }
}