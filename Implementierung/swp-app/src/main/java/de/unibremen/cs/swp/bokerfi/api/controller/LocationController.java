package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.*;
import de.unibremen.cs.swp.bokerfi.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/locations")
public class LocationController {

    private final LocationService locationService;
    private final LocationCreateService locationCreateService;
    private final LocationDeleteService locationDeleteService;
    private final LocationUpdateService locationUpdateService;

    public LocationController(LocationService locationService,
                              LocationCreateService locationCreateService,
                              LocationDeleteService locationDeleteService,
                              LocationUpdateService locationUpdateService) {
        this.locationService = locationService;
        this.locationCreateService = locationCreateService;
        this.locationDeleteService = locationDeleteService;
        this.locationUpdateService = locationUpdateService;
    }

    @GetMapping
    public List<LocationDTO> listLocations(Pageable pageable) {
        return locationService.findAll(null, pageable);
    }

    @PostMapping
    public ResponseEntity<LocationDTO> createLocation(@Valid @RequestBody LocationCreateDTO dto) {
        LocationDTO saved = locationCreateService.create(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.id())
                .toUri();

        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocationDTO> getLocationById(@PathVariable Long id) {
        VersionedDTO<LocationDTO> versionedDto = locationService.findById(id);
        return ResponseEntity.ok()
                .eTag("\"" + versionedDto.getVersion() + "\"")
                .body(versionedDto.getDto());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id) {
        locationDeleteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<LocationDTO> updateLocationPatch(@PathVariable Long id,
                                                           @RequestBody @Valid LocationUpdateDTO dto,
                                                           @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        VersionedDTO<LocationDTO> updated = locationUpdateService.applyUpdate(dto, id, ifMatch);
        return ResponseEntity.ok()
                .eTag("\"" + updated.getVersion() + "\"")
                .body(updated.getDto());
    }

    @PutMapping("/{id}")
    public ResponseEntity<LocationDTO> updateLocationPut(@PathVariable Long id,
                                                         @RequestBody @Valid LocationUpdateDTO dto,
                                                         @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        VersionedDTO<LocationDTO> updated = locationUpdateService.applyUpdate(dto, id, ifMatch);
        return ResponseEntity.ok()
                .eTag("\"" + updated.getVersion() + "\"")
                .body(updated.getDto());
    }
}
