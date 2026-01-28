package de.unibremen.cs.swp.bokerfi.service.person;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.FacilityDeleteService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class FacilityDeleteServiceTest {

    @Test
    void delete_shouldThrowException_whenUserUuidIsNull() {
        // Arrange
        FacilityRepository facilityRepository = mock(FacilityRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        FacilityDeleteService service =
                new FacilityDeleteService(facilityRepository, personRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L, null));

        verifyNoInteractions(personRepository);
        verifyNoInteractions(facilityRepository);
    }

    @Test
    void delete_shouldThrowException_whenUserDoesNotExist() {
        // Arrange
        FacilityRepository facilityRepository = mock(FacilityRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        when(personRepository.findByUuid(10L)).thenReturn(Optional.empty());

        FacilityDeleteService service =
                new FacilityDeleteService(facilityRepository, personRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L, 10L));

        verify(personRepository, times(1)).findByUuid(10L);
        verifyNoInteractions(facilityRepository);
    }

    @Test
    void delete_shouldThrowException_whenUserIsNotAdmin() {
        // Arrange
        FacilityRepository facilityRepository = mock(FacilityRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        Person user = new Person();
        user.setRole(UserRole.USER); // kein ADMIN

        when(personRepository.findByUuid(10L)).thenReturn(Optional.of(user));

        FacilityDeleteService service =
                new FacilityDeleteService(facilityRepository, personRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L, 10L));

        verify(personRepository, times(1)).findByUuid(10L);
        verifyNoInteractions(facilityRepository);
    }

    @Test
    void delete_shouldThrowException_whenFacilityDoesNotExist() {
        // Arrange
        FacilityRepository facilityRepository = mock(FacilityRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        Person admin = new Person();
        admin.setRole(UserRole.ADMIN);

        when(personRepository.findByUuid(10L)).thenReturn(Optional.of(admin));
        when(facilityRepository.findByUuid(1L)).thenReturn(Optional.empty());

        FacilityDeleteService service =
                new FacilityDeleteService(facilityRepository, personRepository);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.delete(1L, 10L));

        verify(personRepository, times(1)).findByUuid(10L);
        verify(facilityRepository, times(1)).findByUuid(1L);
        verify(facilityRepository, never()).delete(any());
    }

    @Test
    void delete_shouldDeleteFacility_whenUserIsAdmin() {
        // Arrange
        FacilityRepository facilityRepository = mock(FacilityRepository.class);
        PersonRepository personRepository = mock(PersonRepository.class);

        Person admin = new Person();
        admin.setRole(UserRole.ADMIN);

        Facility facility = new Facility();
        facility.setUuid(1L);

        when(personRepository.findByUuid(10L)).thenReturn(Optional.of(admin));
        when(facilityRepository.findByUuid(1L)).thenReturn(Optional.of(facility));

        FacilityDeleteService service =
                new FacilityDeleteService(facilityRepository, personRepository);

        // Act
        service.delete(1L, 10L);

        // Assert
        verify(personRepository, times(1)).findByUuid(10L);
        verify(facilityRepository, times(1)).findByUuid(1L);
        verify(facilityRepository, times(1)).delete(facility);
        verify(facilityRepository, times(1)).flush();
    }
}

