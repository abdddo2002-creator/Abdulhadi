package de.unibremen.cs.swp.bokerfi.service.person;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonCreateServiceTest {

    @Mock
    private PersonRepository repository;

    @Mock
    private PersonCreateMapper createMapper;

    @Mock
    private PersonMapper responseMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PersonCreateService service;

    @Test
    void createPerson_shouldSaveNewPerson_whenEmailNotExists() {
        // Arrange
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "maxmus@offline.de",
                "Max",
                "Mustermann",
                "start123"
        );

        Person entity = new Person();
        entity.setPasswordHash("start123");
        entity.setRole(UserRole.USER);

        Person savedEntity = new Person();
        savedEntity.setEmail("maxmus@offline.de");
        savedEntity.setFirstName("Max");
        savedEntity.setLastName("Mustermann");
        savedEntity.setPasswordHash("hashedPassword");
        savedEntity.setRole(UserRole.USER);
        savedEntity.setUuid(1L);

        PersonDTO expectedDto = new PersonDTO(
                "Max",
                "Mustermann",
                "maxmus@offline.de",
                1L,
                UserRole.USER
        );

        when(repository.findByEmail(inputDto.email()))
                .thenReturn(Optional.empty());

        when(createMapper.toEntity(inputDto))
                .thenReturn(entity);

        when(passwordEncoder.encode("start123"))
                .thenReturn("hashedPassword");

        when(repository.save(any(Person.class)))
                .thenReturn(savedEntity);

        when(responseMapper.toDto(savedEntity))
                .thenReturn(expectedDto);

        // Act
        PersonDTO result = service.create(inputDto);

        // Assert
        assertEquals(expectedDto, result);

        // Verifiziere dass save mit gehashtem Passwort und korrekter Rolle aufgerufen wurde
        verify(repository).save(argThat(person ->
                "hashedPassword".equals(person.getPasswordHash()) &&
                        UserRole.USER.equals(person.getRole())
        ));

        // Verifiziere die Reihenfolge der Aufrufe
        verify(repository).findByEmail(inputDto.email());
        verify(createMapper).toEntity(inputDto);
        verify(passwordEncoder).encode("start123");
        verify(responseMapper).toDto(savedEntity);
    }

    @Test
    void createPerson_shouldThrowException_whenEmailAlreadyExists() {
        // Arrange
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "stst@offline.de",
                "Stefanie",
                "Studentin",
                "password"
        );

        Person entity = new Person();
        entity.setEmail("stst@offline.de");
        entity.setPasswordHash("password");

        when(createMapper.toEntity(inputDto))
                .thenReturn(entity);

        // beforeSave() wird VOR validate() aufgerufen, also muss der PasswordEncoder gemockt sein
        when(passwordEncoder.encode("password"))
                .thenReturn("hashedPassword");

        when(repository.findByEmail(inputDto.email()))
                .thenReturn(Optional.of(new Person()));

        // Act & Assert
        BokerfiException exception = assertThrows(
                BokerfiException.class,
                () -> service.create(inputDto)
        );

        assertEquals(
                BokerfiErrorCode.EMAIL_ALREADY_EXISTS,
                exception.getBokerfiErrorCode()
        );

        verify(createMapper).toEntity(inputDto);
        verify(passwordEncoder).encode("password"); // beforeSave() wurde aufgerufen
        verify(repository).findByEmail(inputDto.email());
        verify(repository, never()).save(any()); // save() wurde NICHT aufgerufen
        verify(responseMapper, never()).toDto(any());
    }

    @Test
    void createPerson_shouldSetDefaultRole_whenRoleIsNull() {
        // Arrange
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "test@offline.de",
                "Test",
                "User",
                "password"
        );

        Person entity = new Person();
        entity.setPasswordHash("password");
        entity.setRole(null); // Keine Rolle initial gesetzt

        Person savedEntity = new Person();
        savedEntity.setEmail("test@offline.de");
        savedEntity.setFirstName("Test");
        savedEntity.setLastName("User");
        savedEntity.setPasswordHash("hashedPassword");
        savedEntity.setRole(UserRole.USER); // Nach beforeSave() gesetzt
        savedEntity.setUuid(1L);

        PersonDTO expectedDto = new PersonDTO(
                "Test",
                "User",
                "test@offline.de",
                1L,
                UserRole.USER
        );

        when(repository.findByEmail(inputDto.email()))
                .thenReturn(Optional.empty());

        when(createMapper.toEntity(inputDto))
                .thenReturn(entity);

        when(passwordEncoder.encode("password"))
                .thenReturn("hashedPassword");

        when(repository.save(any(Person.class)))
                .thenReturn(savedEntity);

        when(responseMapper.toDto(savedEntity))
                .thenReturn(expectedDto);

        // Act
        PersonDTO result = service.create(inputDto);

        // Assert
        assertEquals(expectedDto, result);

        // Verifiziere dass die Default-Rolle USER gesetzt wurde
        verify(repository).save(argThat(person ->
                UserRole.USER.equals(person.getRole())
        ));

        verify(repository).findByEmail(inputDto.email());
        verify(createMapper).toEntity(inputDto);
        verify(passwordEncoder).encode("password");
        verify(responseMapper).toDto(savedEntity);
    }

    @Test
    void createPerson_shouldHashPassword_beforeSaving() {
        // Arrange
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "hash@test.de",
                "Hash",
                "Test",
                "plainPassword123"
        );

        Person entity = new Person();
        entity.setPasswordHash("plainPassword123"); // Klartext vom Mapper

        Person savedEntity = new Person();
        savedEntity.setEmail("hash@test.de");
        savedEntity.setFirstName("Hash");
        savedEntity.setLastName("Test");
        savedEntity.setPasswordHash("$2a$10$hashedPassword"); // Gehashtes Passwort
        savedEntity.setRole(UserRole.USER);
        savedEntity.setUuid(1L);

        PersonDTO expectedDto = new PersonDTO(
                "Hash",
                "Test",
                "hash@test.de",
                1L,
                UserRole.USER
        );

        when(repository.findByEmail(inputDto.email()))
                .thenReturn(Optional.empty());

        when(createMapper.toEntity(inputDto))
                .thenReturn(entity);

        when(passwordEncoder.encode("plainPassword123"))
                .thenReturn("$2a$10$hashedPassword");

        when(repository.save(any(Person.class)))
                .thenReturn(savedEntity);

        when(responseMapper.toDto(savedEntity))
                .thenReturn(expectedDto);

        // Act
        PersonDTO result = service.create(inputDto);

        // Assert
        assertNotNull(result);
        assertEquals(expectedDto, result);

        // Verifiziere dass das Passwort gehasht wurde
        verify(passwordEncoder).encode("plainPassword123");

        // Verifiziere dass save mit dem gehashten Passwort aufgerufen wurde
        verify(repository).save(argThat(person ->
                "$2a$10$hashedPassword".equals(person.getPasswordHash())
        ));
    }
}