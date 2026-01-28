package de.unibremen.cs.swp.bokerfi.service.person;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.PersonDeleteService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PersonDeleteServiceTest {

    // ========== Tests für delete(Long uuid, Long adminUuid) ==========

    @Test
    void delete_shouldThrowException_whenUuidIsNull() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(null, null));

        verifyNoInteractions(personRepository);
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void delete_shouldThrowException_whenAdminUuidProvidedButAdminDoesNotExist() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        when(personRepository.findByUuid(99L)).thenReturn(Optional.empty());

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L, 99L));

        verify(personRepository, times(1)).findByUuid(99L);
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void delete_shouldThrowException_whenAdminUuidProvidedButUserIsNotAdmin() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person regularUser = new Person();
        regularUser.setUuid(99L);
        regularUser.setRole(UserRole.USER);

        when(personRepository.findByUuid(99L)).thenReturn(Optional.of(regularUser));

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L, 99L));

        verify(personRepository, times(1)).findByUuid(99L);
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void delete_shouldThrowException_whenPersonToDeleteDoesNotExist() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person admin = new Person();
        admin.setUuid(99L);
        admin.setRole(UserRole.ADMIN);

        when(personRepository.findByUuid(99L)).thenReturn(Optional.of(admin));
        when(personRepository.findByUuid(1L)).thenReturn(Optional.empty());

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L, 99L));

        verify(personRepository, times(1)).findByUuid(99L);
        verify(personRepository, times(1)).findByUuid(1L);
        verify(personRepository, never()).delete(any());
    }

    @Test
    void delete_shouldDeletePerson_whenAdminDeletesRegularUser() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person admin = new Person();
        admin.setUuid(99L);
        admin.setRole(UserRole.ADMIN);

        Person userToDelete = new Person();
        userToDelete.setUuid(1L);
        userToDelete.setRole(UserRole.USER);

        when(personRepository.findByUuid(99L)).thenReturn(Optional.of(admin));
        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(userToDelete));
        when(reservationRepository.findAll()).thenReturn(List.of());

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act
        service.delete(1L, 99L);

        // Assert
        verify(personRepository, times(1)).findByUuid(99L);
        verify(personRepository, times(1)).findByUuid(1L);
        verify(personRepository, times(1)).delete(userToDelete);
        verify(personRepository, times(1)).flush();
    }

    @Test
    void delete_shouldDeletePerson_whenAdminUuidIsNull() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person userToDelete = new Person();
        userToDelete.setUuid(1L);
        userToDelete.setRole(UserRole.USER);

        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(userToDelete));
        when(reservationRepository.findAll()).thenReturn(List.of());

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act
        service.delete(1L, null);

        // Assert
        verify(personRepository, times(1)).findByUuid(1L);
        verify(personRepository, times(1)).delete(userToDelete);
        verify(personRepository, times(1)).flush();
    }

    // ========== Tests für preDelete() - Letzter Admin ==========

    @Test
    void delete_shouldThrowException_whenDeletingLastAdmin() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person lastAdmin = new Person();
        lastAdmin.setUuid(1L);
        lastAdmin.setRole(UserRole.ADMIN);

        Person user1 = new Person();
        user1.setUuid(2L);
        user1.setRole(UserRole.USER);

        Person user2 = new Person();
        user2.setUuid(3L);
        user2.setRole(UserRole.MANAGER);

        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(lastAdmin));
        when(personRepository.findAll()).thenReturn(Arrays.asList(lastAdmin, user1, user2));

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L, null));

        verify(personRepository, times(1)).findByUuid(1L);
        verify(personRepository, times(1)).findAll();
        verify(personRepository, never()).delete(any());
    }

    @Test
    void delete_shouldDeleteAdmin_whenMultipleAdminsExist() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person admin1 = new Person();
        admin1.setUuid(1L);
        admin1.setRole(UserRole.ADMIN);

        Person admin2 = new Person();
        admin2.setUuid(2L);
        admin2.setRole(UserRole.ADMIN);

        Person user = new Person();
        user.setUuid(3L);
        user.setRole(UserRole.USER);

        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(admin1));
        when(personRepository.findAll()).thenReturn(Arrays.asList(admin1, admin2, user));
        when(reservationRepository.findAll()).thenReturn(List.of());

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act
        service.delete(1L, null);

        // Assert
        verify(personRepository, times(1)).findByUuid(1L);
        verify(personRepository, times(1)).findAll();
        verify(personRepository, times(1)).delete(admin1);
        verify(personRepository, times(1)).flush();
    }

    // ========== Tests für preDelete() - Reservierungen löschen ==========

    @Test
    void delete_shouldDeleteUserReservations_beforeDeletingUser() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person userToDelete = new Person();
        userToDelete.setUuid(1L);
        userToDelete.setRole(UserRole.USER);

        Person otherUser = new Person();
        otherUser.setUuid(2L);
        otherUser.setRole(UserRole.USER);

        Reservation reservation1 = new Reservation();
        reservation1.setUuid(101L);
        reservation1.setPerson(userToDelete);

        Reservation reservation2 = new Reservation();
        reservation2.setUuid(102L);
        reservation2.setPerson(userToDelete);

        Reservation otherReservation = new Reservation();
        otherReservation.setUuid(103L);
        otherReservation.setPerson(otherUser);

        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(userToDelete));
        when(reservationRepository.findAll()).thenReturn(Arrays.asList(reservation1, reservation2, otherReservation));

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act
        service.delete(1L, null);

        // Assert
        ArgumentCaptor<List<Reservation>> captor = ArgumentCaptor.forClass(List.class);

        verify(personRepository, times(1)).findByUuid(1L);
        verify(reservationRepository, times(1)).findAll();
        verify(reservationRepository, times(1)).deleteAll(captor.capture());
        verify(reservationRepository, times(1)).flush();
        verify(personRepository, times(1)).delete(userToDelete);
        verify(personRepository, times(1)).flush();

        // Check captured list
        List<Reservation> deletedReservations = captor.getValue();
        assertEquals(2, deletedReservations.size());
        assertTrue(deletedReservations.contains(reservation1));
        assertTrue(deletedReservations.contains(reservation2));
    }

    @Test
    void delete_shouldNotDeleteReservations_whenUserHasNoReservations() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person userToDelete = new Person();
        userToDelete.setUuid(1L);
        userToDelete.setRole(UserRole.USER);

        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(userToDelete));
        when(reservationRepository.findAll()).thenReturn(List.of());

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act
        service.delete(1L, null);

        // Assert
        verify(personRepository, times(1)).findByUuid(1L);
        verify(reservationRepository, times(1)).findAll();
        verify(reservationRepository, never()).deleteAll(anyList());
        verify(personRepository, times(1)).delete(userToDelete);
        verify(personRepository, times(1)).flush();
    }

    @Test
    void delete_shouldHandleReservationsWithNullPerson() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person userToDelete = new Person();
        userToDelete.setUuid(1L);
        userToDelete.setRole(UserRole.USER);

        Reservation reservationWithoutPerson = new Reservation();
        reservationWithoutPerson.setUuid(101L);
        reservationWithoutPerson.setPerson(null);

        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(userToDelete));
        when(reservationRepository.findAll()).thenReturn(List.of(reservationWithoutPerson));

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act
        service.delete(1L, null);

        // Assert
        verify(personRepository, times(1)).findByUuid(1L);
        verify(reservationRepository, times(1)).findAll();
        verify(reservationRepository, never()).deleteAll(anyList());
        verify(personRepository, times(1)).delete(userToDelete);
        verify(personRepository, times(1)).flush();
    }

    // ========== Komplexer Integrationstest ==========

    @Test
    void delete_shouldDeleteAdminWithReservations_whenMultipleAdminsExist() {
        // Arrange
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);

        Person adminToDelete = new Person();
        adminToDelete.setUuid(1L);
        adminToDelete.setRole(UserRole.ADMIN);

        Person otherAdmin = new Person();
        otherAdmin.setUuid(2L);
        otherAdmin.setRole(UserRole.ADMIN);

        Reservation adminReservation = new Reservation();
        adminReservation.setUuid(101L);
        adminReservation.setPerson(adminToDelete);

        when(personRepository.findByUuid(1L)).thenReturn(Optional.of(adminToDelete));
        when(personRepository.findAll()).thenReturn(Arrays.asList(adminToDelete, otherAdmin));
        when(reservationRepository.findAll()).thenReturn(List.of(adminReservation));

        PersonDeleteService service = new PersonDeleteService(personRepository, reservationRepository);

        // Act
        service.delete(1L, null);

        // Assert
        ArgumentCaptor<List<Reservation>> captor = ArgumentCaptor.forClass(List.class);

        verify(personRepository, times(1)).findByUuid(1L);
        verify(personRepository, times(1)).findAll(); // Admin-Count-Check
        verify(reservationRepository, times(1)).findAll();
        verify(reservationRepository, times(1)).deleteAll(captor.capture());
        verify(reservationRepository, times(1)).flush();
        verify(personRepository, times(1)).delete(adminToDelete);
        verify(personRepository, times(1)).flush();

        // Check captured list
        List<Reservation> deletedReservations = captor.getValue();
        assertEquals(1, deletedReservations.size());
        assertTrue(deletedReservations.contains(adminReservation));
    }
}
