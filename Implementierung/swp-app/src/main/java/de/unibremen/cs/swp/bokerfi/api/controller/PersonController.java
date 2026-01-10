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
        // Wir rufen den Service auf, den wir oben in Schritt 1 angepasst haben
        Optional<Person> person = personService.findByEmail(email);

        // Wir geben ein DTO zurück, keine Entity (sauberer Stil)
        return person.map(p -> ResponseEntity.ok(personMapper.toDto(p)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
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

        // GEÄNDERT: Der Service gibt jetzt direkt ein PersonDTO zurück!
        // Vorher: final Person savedPerson = ...
        final PersonDTO savedDto = personCreateService.createPerson(personCreateDTO);

        // GELÖSCHT: Wir brauchen den Mapper hier nicht mehr, da savedDto schon das DTO ist.
        // final PersonDTO responseDTO = personMapper.toDto(savedPerson); <--- Das fällt weg

        // GEÄNDERT: Zugriff auf die ID nun über das DTO
        // ACHTUNG: Falls PersonDTO ein 'record' ist, heißt es .uuid().
        // Falls es eine normale Klasse ist, heißt es .getUuid().
        // Ich gehe hier von einem record aus (passend zu personCreateDTO.email()):
        final URI location = URI.create("/api/persons/" + savedDto.uuid());

        // Wir geben das DTO direkt zurück
        return ResponseEntity.created(location).body(savedDto);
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
