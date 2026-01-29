package de.unibremen.cs.swp.bokerfi.service.person;


import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonUpdateDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.PersonUpdateService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PersonUpdateServiceTest {

    // ========== Tests für applyUpdate() - Basis-Validierung ==========

    @Test
    void applyUpdate_shouldThrowException_whenPersonDoesNotExist() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonUpdateMapper updateMapper = mock(PersonUpdateMapper.class);
        PersonMapper responseMapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        PersonUpdateService service = new PersonUpdateService(
                repository, updateMapper, responseMapper, passwordEncoder);

        PersonUpdateDTO updateDTO = new PersonUpdateDTO("Jane", "Smith", null);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.applyUpdate(updateDTO, 1L, "\"1\""));

        verify(repository, times(1)).findByUuid(1L);
        verifyNoInteractions(updateMapper);
        verifyNoInteractions(responseMapper);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void applyUpdate_shouldThrowException_whenVersionMismatch() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonUpdateMapper updateMapper = mock(PersonUpdateMapper.class);
        PersonMapper responseMapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setVersion(5L); // Aktuelle Version ist 5

        when(repository.findByUuid(1L)).thenReturn(Optional.of(person));

        PersonUpdateService service = new PersonUpdateService(
                repository, updateMapper, responseMapper, passwordEncoder);

        PersonUpdateDTO updateDTO = new PersonUpdateDTO("Jane", "Smith", null);

        // Act + Assert - Client sendet alte Version 3
        assertThrows(BokerfiException.class,
                () -> service.applyUpdate(updateDTO, 1L, "\"3\""));

        verify(repository, times(1)).findByUuid(1L);
        verify(repository, never()).save(any());
        verifyNoInteractions(updateMapper);
        verifyNoInteractions(responseMapper);
        verifyNoInteractions(passwordEncoder);
    }

    // ========== Tests für applyUpdate() - Erfolgreiche Updates ==========

    @Test
    void applyUpdate_shouldUpdatePerson_whenDataIsValid() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonUpdateMapper updateMapper = mock(PersonUpdateMapper.class);
        PersonMapper responseMapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person originalPerson = new Person();
        originalPerson.setUuid(1L);
        originalPerson.setFirstName("John");
        originalPerson.setLastName("Doe");
        originalPerson.setEmail("john@example.com");
        originalPerson.setRole(UserRole.USER);
        originalPerson.setVersion(3L);

        Person updatedPerson = new Person();
        updatedPerson.setUuid(1L);
        updatedPerson.setFirstName("Jane");
        updatedPerson.setLastName("Smith");
        updatedPerson.setEmail("john@example.com");
        updatedPerson.setRole(UserRole.USER);
        updatedPerson.setVersion(3L);

        Person savedPerson = new Person();
        savedPerson.setUuid(1L);
        savedPerson.setFirstName("Jane");
        savedPerson.setLastName("Smith");
        savedPerson.setEmail("john@example.com");
        savedPerson.setRole(UserRole.USER);
        savedPerson.setVersion(4L); // Version wurde von JPA erhöht

        PersonDTO responseDTO = new PersonDTO("Jane", "Smith", "john@example.com", 1L, "USER");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(originalPerson));
        when(updateMapper.applyUpdate(any(PersonUpdateDTO.class), any(Person.class)))
                .thenReturn(updatedPerson);
        when(repository.save(updatedPerson)).thenReturn(savedPerson);
        when(responseMapper.toDto(savedPerson)).thenReturn(responseDTO);

        PersonUpdateService service = new PersonUpdateService(
                repository, updateMapper, responseMapper, passwordEncoder);

        PersonUpdateDTO updateDTO = new PersonUpdateDTO("Jane", "Smith", null);

        // Act
        VersionedDTO<PersonDTO> result = service.applyUpdate(updateDTO, 1L, "\"3\"");

        // Assert
        assertNotNull(result);
        assertEquals("Jane", result.getDto().firstName());
        assertEquals("Smith", result.getDto().lastName());
        assertEquals("john@example.com", result.getDto().email());
        assertEquals(4L, result.getVersion()); // Neue Version

        verify(repository, times(1)).findByUuid(1L);
        verify(updateMapper, times(1)).applyUpdate(updateDTO, originalPerson);
        verify(repository, times(1)).save(updatedPerson);
        verify(responseMapper, times(1)).toDto(savedPerson);
        verifyNoInteractions(passwordEncoder); // Kein Passwort-Update
    }

    @Test
    void applyUpdate_shouldUpdatePersonWithoutPassword_whenPasswordIsNull() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonUpdateMapper updateMapper = mock(PersonUpdateMapper.class);
        PersonMapper responseMapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setPasswordHash("$2a$10$oldHashedPassword");
        person.setVersion(2L);

        Person updatedPerson = new Person();
        updatedPerson.setUuid(1L);
        updatedPerson.setFirstName("Jane");
        updatedPerson.setLastName("Smith");
        updatedPerson.setPasswordHash("$2a$10$oldHashedPassword"); // Passwort bleibt gleich
        updatedPerson.setVersion(2L);

        Person savedPerson = new Person();
        savedPerson.setUuid(1L);
        savedPerson.setFirstName("Jane");
        savedPerson.setLastName("Smith");
        savedPerson.setPasswordHash("$2a$10$oldHashedPassword");
        savedPerson.setVersion(3L);

        PersonDTO responseDTO = new PersonDTO("Jane", "Smith", "john@example.com", 1L, "USER");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(updateMapper.applyUpdate(any(PersonUpdateDTO.class), any(Person.class)))
                .thenReturn(updatedPerson);
        when(repository.save(updatedPerson)).thenReturn(savedPerson);
        when(responseMapper.toDto(savedPerson)).thenReturn(responseDTO);

        PersonUpdateService service = new PersonUpdateService(
                repository, updateMapper, responseMapper, passwordEncoder);

        PersonUpdateDTO updateDTO = new PersonUpdateDTO("Jane", "Smith", null);

        // Act
        VersionedDTO<PersonDTO> result = service.applyUpdate(updateDTO, 1L, "\"2\"");

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(updateMapper, times(1)).applyUpdate(updateDTO, person);
        verify(repository, times(1)).save(updatedPerson);
        verify(responseMapper, times(1)).toDto(savedPerson);
        verifyNoInteractions(passwordEncoder); // Kein Passwort-Update
    }

    @Test
    void applyUpdate_shouldUpdatePersonWithoutPassword_whenPasswordIsBlank() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonUpdateMapper updateMapper = mock(PersonUpdateMapper.class);
        PersonMapper responseMapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setPasswordHash("$2a$10$oldHashedPassword");
        person.setVersion(2L);

        Person updatedPerson = new Person();
        updatedPerson.setUuid(1L);
        updatedPerson.setFirstName("Jane");
        updatedPerson.setLastName("Smith");
        updatedPerson.setPasswordHash("$2a$10$oldHashedPassword");
        updatedPerson.setVersion(2L);

        Person savedPerson = new Person();
        savedPerson.setUuid(1L);
        savedPerson.setFirstName("Jane");
        savedPerson.setLastName("Smith");
        savedPerson.setPasswordHash("$2a$10$oldHashedPassword");
        savedPerson.setVersion(3L);

        PersonDTO responseDTO = new PersonDTO("Jane", "Smith", "john@example.com", 1L, "USER");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(updateMapper.applyUpdate(any(PersonUpdateDTO.class), any(Person.class)))
                .thenReturn(updatedPerson);
        when(repository.save(updatedPerson)).thenReturn(savedPerson);
        when(responseMapper.toDto(savedPerson)).thenReturn(responseDTO);

        PersonUpdateService service = new PersonUpdateService(
                repository, updateMapper, responseMapper, passwordEncoder);

        PersonUpdateDTO updateDTO = new PersonUpdateDTO("Jane", "Smith", "   "); // Blank password

        // Act
        VersionedDTO<PersonDTO> result = service.applyUpdate(updateDTO, 1L, "\"2\"");

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(updateMapper, times(1)).applyUpdate(updateDTO, person);
        verify(repository, times(1)).save(updatedPerson);
        verify(responseMapper, times(1)).toDto(savedPerson);
        verifyNoInteractions(passwordEncoder); // Kein Passwort-Update bei blank
    }

    // ========== Tests für validate() - Passwort-Encoding ==========

    @Test
    void applyUpdate_shouldEncodePassword_whenPasswordIsProvided() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonUpdateMapper updateMapper = mock(PersonUpdateMapper.class);
        PersonMapper responseMapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setPasswordHash("$2a$10$oldHashedPassword");
        person.setVersion(2L);

        Person updatedPerson = new Person();
        updatedPerson.setUuid(1L);
        updatedPerson.setFirstName("Jane");
        updatedPerson.setLastName("Smith");
        updatedPerson.setPasswordHash("$2a$10$oldHashedPassword");
        updatedPerson.setVersion(2L);

        Person savedPerson = new Person();
        savedPerson.setUuid(1L);
        savedPerson.setFirstName("Jane");
        savedPerson.setLastName("Smith");
        savedPerson.setPasswordHash("$2a$10$newHashedPassword");
        savedPerson.setVersion(3L);

        PersonDTO responseDTO = new PersonDTO("Jane", "Smith", "john@example.com", 1L, "USER");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(updateMapper.applyUpdate(any(PersonUpdateDTO.class), any(Person.class)))
                .thenReturn(updatedPerson);
        when(passwordEncoder.encode("newPassword123")).thenReturn("$2a$10$newHashedPassword");
        when(repository.save(updatedPerson)).thenReturn(savedPerson);
        when(responseMapper.toDto(savedPerson)).thenReturn(responseDTO);

        PersonUpdateService service = new PersonUpdateService(
                repository, updateMapper, responseMapper, passwordEncoder);

        PersonUpdateDTO updateDTO = new PersonUpdateDTO("Jane", "Smith", "newPassword123");

        // Act
        VersionedDTO<PersonDTO> result = service.applyUpdate(updateDTO, 1L, "\"2\"");

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(updateMapper, times(1)).applyUpdate(updateDTO, person);
        verify(passwordEncoder, times(1)).encode("newPassword123");
        verify(repository, times(1)).save(updatedPerson);
        verify(responseMapper, times(1)).toDto(savedPerson);
    }

    // ========== Tests für ETag-Handling ==========

    @Test
    void applyUpdate_shouldHandleETagWithQuotes() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonUpdateMapper updateMapper = mock(PersonUpdateMapper.class);
        PersonMapper responseMapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setVersion(5L);

        Person updatedPerson = new Person();
        updatedPerson.setUuid(1L);
        updatedPerson.setFirstName("Jane");
        updatedPerson.setLastName("Smith");
        updatedPerson.setVersion(5L);

        Person savedPerson = new Person();
        savedPerson.setUuid(1L);
        savedPerson.setFirstName("Jane");
        savedPerson.setLastName("Smith");
        savedPerson.setVersion(6L);

        PersonDTO responseDTO = new PersonDTO("Jane", "Smith", "john@example.com", 1L, "USER");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(updateMapper.applyUpdate(any(PersonUpdateDTO.class), any(Person.class)))
                .thenReturn(updatedPerson);
        when(repository.save(updatedPerson)).thenReturn(savedPerson);
        when(responseMapper.toDto(savedPerson)).thenReturn(responseDTO);

        PersonUpdateService service = new PersonUpdateService(
                repository, updateMapper, responseMapper, passwordEncoder);

        PersonUpdateDTO updateDTO = new PersonUpdateDTO("Jane", "Smith", null);

        // Act - ETag mit Anführungszeichen
        VersionedDTO<PersonDTO> result = service.applyUpdate(updateDTO, 1L, "\"5\"");

        // Assert
        assertNotNull(result);
        assertEquals(6L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).save(updatedPerson);
    }

    // ========== Tests für komplexe Szenarien ==========

    @Test
    void applyUpdate_shouldUpdateNameAndPassword_simultaneously() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonUpdateMapper updateMapper = mock(PersonUpdateMapper.class);
        PersonMapper responseMapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setEmail("john@example.com");
        person.setPasswordHash("$2a$10$oldHash");
        person.setRole(UserRole.USER);
        person.setVersion(1L);

        Person updatedPerson = new Person();
        updatedPerson.setUuid(1L);
        updatedPerson.setFirstName("Jane");
        updatedPerson.setLastName("Smith");
        updatedPerson.setEmail("john@example.com");
        updatedPerson.setPasswordHash("$2a$10$oldHash");
        updatedPerson.setRole(UserRole.USER);
        updatedPerson.setVersion(1L);

        Person savedPerson = new Person();
        savedPerson.setUuid(1L);
        savedPerson.setFirstName("Jane");
        savedPerson.setLastName("Smith");
        savedPerson.setEmail("john@example.com");
        savedPerson.setPasswordHash("$2a$10$newHash");
        savedPerson.setRole(UserRole.USER);
        savedPerson.setVersion(2L);

        PersonDTO responseDTO = new PersonDTO("Jane", "Smith", "john@example.com", 1L, "USER");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(updateMapper.applyUpdate(any(PersonUpdateDTO.class), any(Person.class)))
                .thenReturn(updatedPerson);
        when(passwordEncoder.encode("superSecret123")).thenReturn("$2a$10$newHash");
        when(repository.save(updatedPerson)).thenReturn(savedPerson);
        when(responseMapper.toDto(savedPerson)).thenReturn(responseDTO);

        PersonUpdateService service = new PersonUpdateService(
                repository, updateMapper, responseMapper, passwordEncoder);

        PersonUpdateDTO updateDTO = new PersonUpdateDTO("Jane", "Smith", "superSecret123");

        // Act
        VersionedDTO<PersonDTO> result = service.applyUpdate(updateDTO, 1L, "\"1\"");

        // Assert
        assertNotNull(result);
        assertEquals("Jane", result.getDto().firstName());
        assertEquals("Smith", result.getDto().lastName());
        assertEquals(2L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(updateMapper, times(1)).applyUpdate(updateDTO, person);
        verify(passwordEncoder, times(1)).encode("superSecret123");
        verify(repository, times(1)).save(updatedPerson);
        verify(responseMapper, times(1)).toDto(savedPerson);
    }
}