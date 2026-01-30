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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/users")
@Slf4j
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

    @GetMapping
    public List<PersonDTO> getPersons() {
        return personService.findAll();
    }

    @PostMapping
    public ResponseEntity<PersonDTO> createPerson(@Valid @RequestBody PersonCreateDTO dto) {
        PersonDTO savedDto = personCreateService.create(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(savedDto.uuid())
                .toUri();

        return ResponseEntity.created(location).body(savedDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonDTO> getPerson(@PathVariable("id") Long id) {
        VersionedDTO<PersonDTO> versionedDto = personService.findById(id);
        String eTag = "\"" + versionedDto.getVersion() + "\"";
        return ResponseEntity.ok().eTag(eTag).body(versionedDto.getDto());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PersonDTO> updatePersonPatch(
            @PathVariable("id") Long id,
            @Valid @RequestBody PersonUpdateDTO dto,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {

        VersionedDTO<PersonDTO> updated = personUpdateService.applyUpdate(dto, id, ifMatch);
        String newETag = "\"" + updated.getVersion() + "\"";
        return ResponseEntity.ok().eTag(newETag).body(updated.getDto());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonDTO> updatePersonPut(
            @PathVariable("id") Long id,
            @Valid @RequestBody PersonUpdateDTO dto,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {

        VersionedDTO<PersonDTO> updated = personUpdateService.applyUpdate(dto, id, ifMatch);
        String newETag = "\"" + updated.getVersion() + "\"";
        return ResponseEntity.ok().eTag(newETag).body(updated.getDto());
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<Void> activateUserPut(@PathVariable("id") Long id) {
        personService.activate(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Void> activateUserPatch(@PathVariable("id") Long id) {
        personService.activate(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateUserPut(@PathVariable("id") Long id) {
        personService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateUserPatch(@PathVariable("id") Long id) {
        personService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-Admin-Uuid", required = false) Long adminUuid) {

        personDeleteService.delete(id, adminUuid);
        return ResponseEntity.noContent().build();
    }
}
