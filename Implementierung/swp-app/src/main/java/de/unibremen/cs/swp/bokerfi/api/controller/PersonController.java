package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.*;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import de.unibremen.cs.swp.bokerfi.service.PersonDeleteService;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
import de.unibremen.cs.swp.bokerfi.service.PersonUpdateService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@Slf4j
// HIER KEIN @CrossOrigin MEHR! (Das macht jetzt die SecurityConfig zentral)
public class PersonController {

    private final PersonService personService;
    private final PersonCreateService personCreateService;
    private final PersonUpdateService personUpdateService;
    private final PersonDeleteService personDeleteService;

    public PersonController(PersonService personService,
                            PersonCreateService personCreateService,
                            PersonUpdateService personUpdateService,
                            PersonDeleteService personDeleteService) {
        this.personService = personService;
        this.personCreateService = personCreateService;
        this.personUpdateService = personUpdateService;
        this.personDeleteService = personDeleteService;
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<PersonDTO> login(@RequestBody @Valid LoginDTO loginDTO) {
        PersonDTO person = personService.login(loginDTO.email(), loginDTO.password());
        return ResponseEntity.ok(person);
    }

    @GetMapping("/api/persons")
    public List<PersonDTO> getPersons() {
        return personService.findAll();
    }

    @PostMapping("/api/persons")
    public ResponseEntity<PersonDTO> createPerson(@Valid @RequestBody PersonCreateDTO personCreateDTO) {
        final PersonDTO savedDto = personCreateService.create(personCreateDTO);
        final URI location = URI.create("/api/persons/" + savedDto.uuid());
        return ResponseEntity.created(location).body(savedDto);
    }

    @GetMapping("/api/persons/{uuid}")
    public ResponseEntity<PersonDTO> getPerson(@PathVariable("uuid") Long uuid) {
        final VersionedDTO<PersonDTO> versionedDto = personService.findByUuid(uuid);
        String eTag = "\"" + versionedDto.getVersion() + "\"";
        return ResponseEntity.ok().eTag(eTag).body(versionedDto.getDto());
    }

    @PatchMapping("/api/persons/{uuid}")
    public ResponseEntity<PersonDTO> updatePerson(
            @PathVariable Long uuid,
            @Valid @RequestBody PersonUpdateDTO personUpdateDTO,
            @RequestHeader("If-Match") String ifMatch) {

        VersionedDTO<PersonDTO> updated =
                personUpdateService.applyUpdate(personUpdateDTO, uuid, ifMatch);
        String newETag = "\"" + updated.getVersion() + "\"";
        return ResponseEntity.ok().eTag(newETag).body(updated.getDto());
    }

    @DeleteMapping("/api/persons/{uuid}")
    public ResponseEntity<Void> deletePerson(
            @PathVariable Long uuid,
            @RequestHeader(value = "X-Admin-Uuid", required = false) Long adminUuid) {
        personDeleteService.deletePerson(uuid, adminUuid);
        return ResponseEntity.noContent().build();
    }
}