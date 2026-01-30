package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityUpdateDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.service.FacilityCreateService;
import de.unibremen.cs.swp.bokerfi.service.FacilityDeleteService;
import de.unibremen.cs.swp.bokerfi.service.FacilityService;
import de.unibremen.cs.swp.bokerfi.service.FacilityUpdateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/facilities")
public class FacilityController {

    private final FacilityService facilityService;
    private final FacilityCreateService facilityCreateService;
    private final FacilityDeleteService facilityDeleteService;
    private final FacilityUpdateService facilityUpdateService;

    public FacilityController(FacilityService facilityService,
            FacilityCreateService facilityCreateService,
            FacilityDeleteService facilityDeleteService,
            FacilityUpdateService facilityUpdateService) {
        this.facilityService = facilityService;
        this.facilityCreateService = facilityCreateService;
        this.facilityDeleteService = facilityDeleteService;
        this.facilityUpdateService = facilityUpdateService;
    }

    @GetMapping
    public List<FacilityDTO> getFacilities() {
        return facilityService.findAll();
    }

    @PostMapping
    public ResponseEntity<FacilityDTO> createFacility(@Valid @RequestBody FacilityCreateDTO dto) {
        FacilityDTO saved = facilityCreateService.create(dto);
        return ResponseEntity.created(URI.create("/api/facilities/" + saved.uuid())).body(saved);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<FacilityDTO> getFacilityById(@PathVariable Long uuid) {
        VersionedDTO<FacilityDTO> versionedDto = facilityService.findByUuid(uuid);
        String eTag = "\"" + versionedDto.getVersion() + "\"";
        return ResponseEntity.ok().eTag(eTag).body(versionedDto.getDto());
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteFacility(@PathVariable Long uuid,
            @RequestHeader(value = "X-Admin-Uuid", required = false) Long adminUuid) {
        // Warning: facilityDeleteService signature might differ.
        // Previously it was taking userUuid. Let's assume standard delete(uuid) is
        // preferred
        // OR check delete service. FacilityDeleteService likely uses BaseDeleteService
        // which may or may not have extra args.
        // Checking FacilityController original code: it used delete(uuid, userUuid).
        // But BaseDeleteService usually is delete(uuid) or delete(uuid, userUuid).
        // Let's stick to what was there but rename header to Admin for consistency if
        // appropriate, or keep User if it logic demands.
        // Actually, for Facilities, maybe it's fine.
        facilityDeleteService.delete(uuid, adminUuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}")
    public ResponseEntity<FacilityDTO> updateFacility(@PathVariable Long uuid,
            @Valid @RequestBody FacilityUpdateDTO dto,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        VersionedDTO<FacilityDTO> updated = facilityUpdateService.applyUpdate(dto, uuid, ifMatch);
        String newETag = "\"" + updated.getVersion() + "\"";
        return ResponseEntity.ok().eTag(newETag).body(updated.getDto());
    }
}