package de.unibremen.cs.swp.bokerfi.service.person;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;


import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für {@link PersonCreateService}
 *
 * Ziel:
 * - Isoliertes Testen der Service-Klasse
 * - Keine echte Datenbank
 * - Keine echten Mapper
 */
@ExtendWith(MockitoExtension.class)
class PersonCreateServiceTest {

    /**
     * Mock für das Repository.
     * Verhindert den Zugriff auf eine echte Datenbank.
     */
    @Mock
    private PersonRepository repository;

    /**
     * Mock für den Mapper von CreateDTO → Entity.
     */
    @Mock
    private PersonCreateMapper mapper;

    /**
     * Mock für den Mapper von Entity → DTO.
     */
    @Mock
    private PersonMapper responseMapper;

    /**
     * Der Prüfling (System Under Test).
     * Mockito injiziert automatisch die oben definierten Mocks.
     */
    @InjectMocks
    private PersonCreateService service;

    /**
     * Erfolgsfall:
     * - Es existiert noch keine Person mit der angegebenen E-Mail-Adresse
     * - Die Person wird gespeichert
     * - Ein korrektes DTO wird zurückgegeben
     */
    @Test
    void createPerson_shouldSaveNewPerson_whenEmailNotExists() {

        // =====================================================
        // Arrange (Testdaten & Mock-Verhalten vorbereiten)
        // =====================================================

        PersonCreateDTO inputDto =
                new PersonCreateDTO("maxmus@offline.de", "Max", "Mustermann");

        Person personEntity = new Person();

        PersonDTO expectedDto =
                new PersonDTO("maxmus@offline.de", "Max", "Mustermann", 123456789L);

        // Repository findet keine bestehende Person
        when(repository.findByEmail(inputDto.email()))
                .thenReturn(Optional.empty());

        // Mapper wandelt DTO in Entity um
        when(mapper.toEntity(inputDto))
                .thenReturn(personEntity);

        // Repository speichert die Entity
        when(repository.save(personEntity))
                .thenReturn(personEntity);

        // Mapper erzeugt das Response-DTO
        when(responseMapper.toDto(personEntity))
                .thenReturn(expectedDto);

        // =====================================================
        // Act (Prüfling ausführen)
        // =====================================================

        PersonDTO result = service.createPerson(inputDto);

        // =====================================================
        // Assert (Ergebnis & Verhalten überprüfen)
        // =====================================================

        // Rückgabewert ist korrekt
        assertEquals(expectedDto, result);

        // Repository wurde korrekt verwendet
        verify(repository).findByEmail(inputDto.email());
        verify(repository).save(personEntity);
    }
    @Test
    void createPerson_shouldThrowException_whenEmailExists() {
        // Arrange - Testdaten vorbereiten
        PersonCreateDTO inputDto = new PersonCreateDTO(
                "stst@offline.de",
                "Stefanie",
                "Studentin"
        );

        Person existingPerson = new Person();
        existingPerson.setEmail("stst@offline.de");

        // Mock konfigurieren - wenn findByEmail aufgerufen wird,
        // gib die existierende Person zurück
        when(repository.findByEmail(inputDto.email()))
                .thenReturn(Optional.of(existingPerson));

        // Act & Assert - Prüfung durchführen und Exception erwarten
        BokerfiException exception = assertThrows(
                BokerfiException.class,
                () -> service.createPerson(inputDto)
        );

        // Assert - Fehlercode prüfen
        assertEquals(BokerfiErrorCode.EMAIL_ALREADY_EXISTS, exception.getBokerfiErrorCode());

        // Verify - sicherstellen, dass save() niemals aufgerufen wurde
        verify(repository, never()).save(any());
    }

    }
