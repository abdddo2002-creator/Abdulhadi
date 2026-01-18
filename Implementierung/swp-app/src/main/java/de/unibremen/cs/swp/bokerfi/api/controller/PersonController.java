package de.unibremen.cs.swp.bokerfi.api.controller;




import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonUpdateDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import de.unibremen.cs.swp.bokerfi.service.PersonDeleteService;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
import de.unibremen.cs.swp.bokerfi.service.PersonUpdateService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller zur Verwaltung von Personen-Ressourcen.
 */
@RestController
@Slf4j
@CrossOrigin(origins = "*")
public class PersonController {

    private final PersonService personService;
    private final PersonCreateService personCreateService; // NEU
    private final PersonMapper personMapper; // NEU für GET
    private final PersonUpdateService personUpdateService;
    private final PersonDeleteService personDeleteService ;
    // Konstruktor mit allen drei Abhängigkeiten
    public PersonController(PersonService personService,
                            PersonCreateService personCreateService,
                            PersonMapper personMapper,
                            PersonUpdateService personUpdateService,
                            PersonDeleteService personDeleteService) {
        this.personService = personService;
        this.personCreateService = personCreateService;
        this.personMapper = personMapper;
        this.personUpdateService = personUpdateService;
        this.personDeleteService= personDeleteService;
    }

    @GetMapping("/api/persons/login")
    public ResponseEntity<PersonDTO> login(@RequestParam String email) {
        // Der Service liefert jetzt schon Optional<PersonDTO>.
        // Wir müssen nicht mehr mappen, sondern nur noch verpacken.
        return personService.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @GetMapping("/api/persons")
    public List<PersonDTO> getPersons() {
        log.info("Methode getPersons wurde aufgerufen.");
        // Auch hier: Der Service liefert fertig gemappte DTOs.
        return personService.findAll();
    }

    @PostMapping("/api/persons")
    public ResponseEntity<PersonDTO> createPerson(@Valid @RequestBody PersonCreateDTO personCreateDTO) {
        log.info("Erstelle Person: {}", personCreateDTO.lastName());

        // Aufruf der geerbten Methode create()
        final PersonDTO savedDto = personCreateService.create(personCreateDTO);

        final URI location = URI.create("/api/persons/" + savedDto.uuid());
        return ResponseEntity.created(location).body(savedDto);
    }
    // 2. Update mit If-Match Prüfung
    @PatchMapping("/api/persons/{uuid}")
    public ResponseEntity<PersonDTO> updatePerson(
            @PathVariable Long uuid,
            @Valid @RequestBody PersonUpdateDTO personUpdateDTO,
            @RequestHeader("If-Match") String ifMatch) { // Header auslesen

        // Service aufrufen mit ETag
        VersionedDTO<PersonDTO> updated =
                personUpdateService.applyUpdate(personUpdateDTO, uuid, ifMatch);

        // Neuen ETag für die Antwort bauen
        String newETag = "\"" + updated.getVersion() + "\"";

        return ResponseEntity.ok()
                .eTag(newETag)
                .body(updated.getDto());
    }

    @DeleteMapping("/api/persons/{uuid}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long uuid) {
        personDeleteService.deleteById(uuid);
        return ResponseEntity.noContent().build();
    }

    // 1. Einzelabruf mit ETag Header
    @GetMapping("/api/persons/{uuid}")
    public ResponseEntity<PersonDTO> getPerson(@PathVariable("uuid") Long uuid) {
        // Ruft die neue Methode im BaseService auf
        final VersionedDTO<PersonDTO> versionedDto = personService.findByUuid(uuid);

        // ETag bauen (muss in Anführungszeichen sein)
        String eTag = "\"" + versionedDto.getVersion() + "\"";

        return ResponseEntity.ok()
                .eTag(eTag) // Setzt den Header
                .body(versionedDto.getDto());
    }


}
