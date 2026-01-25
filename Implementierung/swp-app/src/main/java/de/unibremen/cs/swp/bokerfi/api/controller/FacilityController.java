package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.service.FacilityCreateService;
import de.unibremen.cs.swp.bokerfi.service.FacilityDeleteService;
import de.unibremen.cs.swp.bokerfi.service.FacilityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    // WICHTIG: Hier müssen die Services stehen, NICHT das Repository!
    private final FacilityService facilityService;
    private final FacilityCreateService facilityCreateService;
    private final FacilityDeleteService facilityDeleteService;

    // Konstruktor Injection für die Services
    public FacilityController(FacilityService facilityService, FacilityCreateService facilityCreateService, FacilityDeleteService facilityDeleteService) {
        this.facilityService = facilityService;
        this.facilityCreateService = facilityCreateService;
        this.facilityDeleteService = facilityDeleteService;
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

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteFacility( @PathVariable Long uuid,
                                                @RequestHeader(value = "X-User-Uuid", required = false) Long userUuid
    ) {
        facilityDeleteService.delete(uuid, userUuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{uuid}")
    public ResponseEntity<FacilityDTO> updateFacility(@PathVariable Long uuid, @RequestBody FacilityCreateDTO dto) {
        FacilityDTO updated = facilityService.update(uuid, dto);
        return ResponseEntity.ok(updated);
    }


}