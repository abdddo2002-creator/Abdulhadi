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
                "Max",
                "Mustermann",
                "maxmus@offline.de",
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

        // FIX: UserRole.USER.name() wandelt das Enum in einen String um
        PersonDTO expectedDto = new PersonDTO(
                "Max",
                "Mustermann",
                "maxmus@offline.de",
                1L,
                UserRole.USER.name()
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

        verify(repository).save(argThat(person ->
                "hashedPassword".equals(person.getPasswordHash()) &&
                        UserRole.USER.equals(person.getRole())
        ));
    }

    @Test
    void createPerson_shouldThrowException_whenEmailAlreadyExists() {
        // Arrange
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "Stefanie",
                "Studentin",
                "stst@offline.de",
                "password"
        );

        Person entity = new Person();
        entity.setEmail("stst@offline.de");
        entity.setPasswordHash("password");

        when(createMapper.toEntity(inputDto)).thenReturn(entity);

        // Simuliere, dass beforeSave() schon läuft
        when(passwordEncoder.encode("password")).thenReturn("hashedPassword");

        // Simuliere, dass die Email schon gefunden wird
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

        verify(repository, never()).save(any());
    }

    @Test
    void createPerson_shouldSetDefaultRole_whenRoleIsNull() {
        // Arrange
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "Test",
                "User",
                "test@offline.de",
                "password"
        );

        Person entity = new Person();
        entity.setPasswordHash("password");
        entity.setRole(null); // Keine Rolle initial

        Person savedEntity = new Person();
        savedEntity.setRole(UserRole.USER); // Sollte auf USER gesetzt werden
        savedEntity.setUuid(1L);

        PersonDTO expectedDto = new PersonDTO(
                "Test",
                "User",
                "test@offline.de",
                1L,
                UserRole.USER.name() // FIX: String statt Enum
        );

        when(repository.findByEmail(inputDto.email())).thenReturn(Optional.empty());
        when(createMapper.toEntity(inputDto)).thenReturn(entity);
        when(passwordEncoder.encode("password")).thenReturn("hashedPassword");
        when(repository.save(any(Person.class))).thenReturn(savedEntity);
        when(responseMapper.toDto(savedEntity)).thenReturn(expectedDto);

        // Act
        PersonDTO result = service.create(inputDto);

        // Assert
        assertEquals(expectedDto, result);

        // Verifiziere Default Role Logik
        verify(repository).save(argThat(person ->
                UserRole.USER.equals(person.getRole())
        ));
    }

    @Test
    void createPerson_shouldHashPassword_beforeSaving() {
        // Arrange
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "Hash",
                "Test",
                "hash@test.de",
                "plainPassword123"
        );

        Person entity = new Person();
        entity.setPasswordHash("plainPassword123");

        Person savedEntity = new Person();
        savedEntity.setPasswordHash("$2a$10$hashedPassword");
        savedEntity.setRole(UserRole.USER);
        savedEntity.setUuid(1L);

        PersonDTO expectedDto = new PersonDTO(
                "Hash",
                "Test",
                "hash@test.de",
                1L,
                UserRole.USER.name() // FIX: String statt Enum
        );

        when(repository.findByEmail(inputDto.email())).thenReturn(Optional.empty());
        when(createMapper.toEntity(inputDto)).thenReturn(entity);
        when(passwordEncoder.encode("plainPassword123")).thenReturn("$2a$10$hashedPassword");
        when(repository.save(any(Person.class))).thenReturn(savedEntity);
        when(responseMapper.toDto(savedEntity)).thenReturn(expectedDto);

        // Act
        service.create(inputDto);

        // Assert
        verify(passwordEncoder).encode("plainPassword123");
        verify(repository).save(argThat(person ->
                "$2a$10$hashedPassword".equals(person.getPasswordHash())
        ));
    }

    // --- NEUER TESTFALL ---

    @Test
    void createPerson_shouldAcceptAdminRole_whenRoleIsProvided() {
        // Dieser Test stellt sicher, dass wenn der Mapper schon eine Rolle (z.B. ADMIN) setzt,
        // der Service diese NICHT mit "USER" überschreibt.

        // Arrange
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "Admin",
                "Boss",
                "admin@bokerfi.de",
                "secret"
        );

        Person entity = new Person();
        entity.setPasswordHash("secret");
        entity.setRole(UserRole.ADMIN); // Mapper liefert schon ADMIN zurück

        Person savedEntity = new Person();
        savedEntity.setRole(UserRole.ADMIN);
        savedEntity.setUuid(200L);

        PersonDTO expectedDto = new PersonDTO(
                "Admin",
                "Boss",
                "admin@bokerfi.de",
                200L,
                UserRole.ADMIN.name() // String "ADMIN"
        );

        when(repository.findByEmail(inputDto.email())).thenReturn(Optional.empty());
        when(createMapper.toEntity(inputDto)).thenReturn(entity);
        when(passwordEncoder.encode("secret")).thenReturn("hashed");
        when(repository.save(any(Person.class))).thenReturn(savedEntity);
        when(responseMapper.toDto(savedEntity)).thenReturn(expectedDto);

        // Act
        PersonDTO result = service.create(inputDto);

        // Assert
        assertEquals(expectedDto, result);

        // Wichtig: Prüfen, dass ADMIN gespeichert wurde und nicht USER
        verify(repository).save(argThat(person ->
                UserRole.ADMIN.equals(person.getRole())
        ));
    }
}