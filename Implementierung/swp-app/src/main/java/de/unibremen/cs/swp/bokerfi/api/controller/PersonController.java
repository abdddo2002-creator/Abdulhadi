package de.unibremen.cs.swp.bokerfi.api.controller;




import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import de.unibremen.cs.swp.bokerfi.service.PersonDeleteService;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
import de.unibremen.cs.swp.bokerfi.service.PersonUpdateService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller zur Verwaltung von Personen-Ressourcen.
 */
@RestController
@Slf4j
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

    @GetMapping("/api/persons")
    public List<PersonDTO> getPersons() { // Rückgabe von DTOs statt Entities
        log.info("Methode getPersons wurde aufgerufen.");
        List<Person> persons = personService.findAll();
        return personMapper.toDtoList(persons); // Umwandlung in DTO-Liste
    }

    @PostMapping("/api/persons")
    public ResponseEntity<PersonDTO> createPerson(@Valid @RequestBody PersonCreateDTO personCreateDTO) {
        // Logge über das DTO
        log.info("Erstelle Person: {}", personCreateDTO.lastName());

        // Nutze den spezialisierten CreateService
        final Person savedPerson = personCreateService.createPerson(personCreateDTO);

        // Mappe das Ergebnis für die Antwort ebenfalls auf ein PersonDTO
        final PersonDTO responseDTO = personMapper.toDto(savedPerson);

        final URI location = URI.create("/api/persons/" + savedPerson.getUuid());

        return ResponseEntity.created(location).body(responseDTO);
    }
    @PatchMapping("/api/persons/{uuid}")
    public ResponseEntity<PersonDTO> updatePerson(
            @PathVariable Long uuid,
            @Valid @RequestBody PersonUpdateDTO personUpdateDTO) {

        PersonDTO updatedPerson =
                personUpdateService.applyUpdate(personUpdateDTO, uuid);

        return ResponseEntity.ok(updatedPerson);
    }
    @DeleteMapping("/api/persons/{uuid}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long uuid) {
        personDeleteService.deleteById(uuid);
        return ResponseEntity.noContent().build();
    }

}
