import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit-Tests für den {@link PersonCreateService}.
 * <p>
 * Diese Klasse prüft die Geschäftslogik isoliert. Das bedeutet, wir testen NICHT
 * gegen eine echte Datenbank, sondern simulieren das Verhalten des Repositories
 * und der Mapper mithilfe von Mockito.
 * </p>
 */
@ExtendWith(MockitoExtension.class) // Aktiviert die Mockito-Funktionalität für diese Testklasse
class PersonCreateServiceTest {

    // --- MOCK DEFINITIONEN ---
    // @Mock erzeugt ein simuliertes Objekt (Attrappe). Wir können programmieren, wie es sich verhält.

    @Mock
    private PersonRepository repository;

    @Mock
    private PersonCreateMapper mapper;

    @Mock
    private PersonMapper responseMapper;

    // --- PRÜFLING (System Under Test) ---
    // @InjectMocks erstellt eine echte Instanz des Services und fügt die oben definierten @Mock-Objekte
    // automatisch in den Konstruktor ein.
    @InjectMocks
    private PersonCreateService service;


    /**
     * Testfall: Erfolgreiches Erstellen einer Person.
     * <p>
     * Szenario: Die E-Mail-Adresse existiert noch nicht im System.
     * Erwartung: Der Service speichert die Person und gibt das korrekte DTO zurück.
     * </p>
     */
    @Test
    @DisplayName("Sollte neue Person speichern, wenn E-Mail noch nicht existiert")
    void createPerson_shouldSaveNewPerson_whenEmailNotExists() {
        // ==========================================
        // 1. ARRANGE (Vorbereitung der Testdaten)
        // ==========================================

        // Eingabe-Daten: Das DTO, das wir an den Service übergeben
        PersonCreateDTO inputDto = new PersonCreateDTO("Max", "Mustermann", "maxmus@offline.de", "USER");

        // Simuliertes Entity-Objekt (Das, was der Mapper "erzeugt" und die DB "speichert")
        Person personEntity = new Person();
        personEntity.setFirstName("Max");
        personEntity.setLastName("Mustermann");
        personEntity.setEmail("maxmus@offline.de");
        // Wir simulieren hier, dass die Datenbank eine UUID vergeben hätte (wichtig für den Vergleich später)
        personEntity.setUuid(999L);

        // Erwartetes Ergebnis: Das DTO, das der Service am Ende zurückgeben soll
        PersonDTO expectedDto = new PersonDTO("Max", "Mustermann", "maxmus@offline.de", 999L);


        // ==========================================
        // 2. MOCK CONFIGURATION (Stubbing)
        // ==========================================
        // Hier definieren wir das Verhalten unserer Abhängigkeiten für diesen spezifischen Testfall.

        // Schritt A: Prüfen, ob Email existiert -> Wir simulieren "Nein" (Optional.empty())
        when(repository.findByEmail(inputDto.email())).thenReturn(Optional.empty());

        // Schritt B: Mapping DTO -> Entity simulieren
        when(mapper.toEntity(inputDto)).thenReturn(personEntity);

        // Schritt C: Speichern simulieren -> Wir geben die Entity zurück (als wäre sie gespeichert worden)
        when(repository.save(personEntity)).thenReturn(personEntity);

        // Schritt D: Mapping Entity -> Return-DTO simulieren
        when(responseMapper.toDto(personEntity)).thenReturn(expectedDto);


        // ==========================================
        // 3. ACT (Ausführung der Methode)
        // ==========================================
        PersonDTO result = service.createPerson(inputDto);


        // ==========================================
        // 4. ASSERT (Überprüfung der Ergebnisse)
        // ==========================================

        // A: Stimmt das zurückgegebene Objekt mit unserer Erwartung überein?
        assertEquals(expectedDto, result, "Das zurückgegebene DTO entspricht nicht dem erwarteten DTO.");

        // B: Wurden die kritischen Methoden im Repository wirklich aufgerufen?
        // Dies stellt sicher, dass der Service nicht einfach "Erfolg" meldet, ohne die DB zu nutzen.
        verify(repository).findByEmail(inputDto.email()); // Hat er vorher geprüft?
        verify(repository).save(personEntity);            // Hat er wirklich gespeichert?
    }

}
