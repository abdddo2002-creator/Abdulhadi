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

    @GetMapping("/{uuid}")
    public ResponseEntity<PersonDTO> getPerson(@PathVariable("uuid") Long uuid) {
        VersionedDTO<PersonDTO> versionedDto = personService.findByUuid(uuid);
        String eTag = "\"" + versionedDto.getVersion() + "\"";
        return ResponseEntity.ok().eTag(eTag).body(versionedDto.getDto());
    }


    @PatchMapping("/{uuid}")
    public ResponseEntity<PersonDTO> updatePersonPatch(
            @PathVariable("uuid") Long uuid,
            @Valid @RequestBody PersonUpdateDTO dto,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {

        VersionedDTO<PersonDTO> updated = personUpdateService.applyUpdate(dto, uuid, ifMatch);
        String newETag = "\"" + updated.getVersion() + "\"";
        return ResponseEntity.ok().eTag(newETag).body(updated.getDto());
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<PersonDTO> updatePersonPut(
            @PathVariable("uuid") Long uuid,
            @Valid @RequestBody PersonUpdateDTO dto,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {

        VersionedDTO<PersonDTO> updated = personUpdateService.applyUpdate(dto, uuid, ifMatch);
        String newETag = "\"" + updated.getVersion() + "\"";
        return ResponseEntity.ok().eTag(newETag).body(updated.getDto());
    }

    @PutMapping("/{uuid}/activate")
    public ResponseEntity<Void> activateUserPut(@PathVariable("uuid") Long uuid) {
        personService.activate(uuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}/activate")
    public ResponseEntity<Void> activateUserPatch(@PathVariable("uuid") Long uuid) {
        personService.activate(uuid);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{uuid}/deactivate")
    public ResponseEntity<Void> deactivateUserPut(@PathVariable("uuid") Long uuid) {
        personService.deactivate(uuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}/deactivate")
    public ResponseEntity<Void> deactivateUserPatch(@PathVariable("uuid") Long uuid) {
        personService.deactivate(uuid);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deletePerson(
            @PathVariable("uuid") Long uuid,
            @RequestHeader(value = "X-Admin-Uuid", required = false) Long adminUuid) {

        personDeleteService.delete(uuid, adminUuid);
        return ResponseEntity.noContent().build();
    }
}
