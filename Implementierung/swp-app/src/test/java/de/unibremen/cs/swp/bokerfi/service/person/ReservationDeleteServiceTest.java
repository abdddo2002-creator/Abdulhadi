package de.unibremen.cs.swp.bokerfi.service.person;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.ReservationDeleteService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ReservationDeleteServiceTest {

    @Test
    void delete_shouldThrowException_whenUserUuidIsNull() {
        ReservationRepository repository = mock(ReservationRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        ReservationDeleteService service = new ReservationDeleteService(repository, personRepository);

        assertThrows(BokerfiException.class, () -> service.delete(1L, null));
    }

    @Test
    void delete_shouldThrowException_whenUserNotFound() {
        ReservationRepository repository = mock(ReservationRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);
        when(personRepository.findByUuid(99L)).thenReturn(Optional.empty());

        ReservationDeleteService service = new ReservationDeleteService(repository, personRepository);

        assertThrows(BokerfiException.class, () -> service.delete(1L, 99L));
    }

    @Test
    void delete_shouldThrowException_whenReservationDoesNotExist() {
        ReservationRepository repository = mock(ReservationRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        Person admin = new Person();
        admin.setUuid(99L);
        admin.setRole(UserRole.ADMIN);
        when(personRepository.findByUuid(99L)).thenReturn(Optional.of(admin));

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        ReservationDeleteService service = new ReservationDeleteService(repository, personRepository);

        assertThrows(BokerfiException.class, () -> service.delete(1L, 99L));
    }

    @Test
    void delete_shouldDeleteReservation_whenUserIsOwner() {
        ReservationRepository repository = mock(ReservationRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        Person owner = new Person();
        owner.setUuid(10L);
        owner.setRole(UserRole.EMPLOYEE);

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setPerson(owner);

        when(personRepository.findByUuid(10L)).thenReturn(Optional.of(owner));
        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));

        ReservationDeleteService service = new ReservationDeleteService(repository, personRepository);

        service.delete(1L, 10L);

        verify(repository, times(1)).delete(reservation);
    }

    @Test
    void delete_shouldDeleteReservation_whenUserIsAdmin() {
        ReservationRepository repository = mock(ReservationRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        Person owner = new Person();
        owner.setUuid(10L);
        owner.setRole(UserRole.EMPLOYEE);

        Person admin = new Person();
        admin.setUuid(99L);
        admin.setRole(UserRole.ADMIN);

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setPerson(owner);

        when(personRepository.findByUuid(99L)).thenReturn(Optional.of(admin));
        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));

        ReservationDeleteService service = new ReservationDeleteService(repository, personRepository);

        service.delete(1L, 99L); // Admin deletes
        verify(repository, times(1)).delete(reservation);
    }

    @Test
    void delete_shouldThrowException_whenUserIsNotOwnerAndNotAdmin() {
        ReservationRepository repository = mock(ReservationRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        Person owner = new Person();
        owner.setUuid(10L);

        Person stranger = new Person();
        stranger.setUuid(20L);
        stranger.setRole(UserRole.EMPLOYEE);

        Reservation reservation = new Reservation();
        reservation.setUuid(1L);
        reservation.setPerson(owner);

        when(personRepository.findByUuid(20L)).thenReturn(Optional.of(stranger));
        when(repository.findByUuid(1L)).thenReturn(Optional.of(reservation));

        ReservationDeleteService service = new ReservationDeleteService(repository, personRepository);

        assertThrows(BokerfiException.class, () -> service.delete(1L, 20L));

        // FIX: any() typisieren, sonst ist delete(...) mehrdeutig
        verify(repository, never()).delete(any(Reservation.class));
    }
}
