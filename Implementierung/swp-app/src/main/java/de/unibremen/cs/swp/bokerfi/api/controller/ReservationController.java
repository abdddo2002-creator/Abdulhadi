package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.ReservationCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.ReservationDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.service.ReservationCreateService;
import de.unibremen.cs.swp.bokerfi.service.ReservationDeleteService;
import de.unibremen.cs.swp.bokerfi.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final ReservationCreateService reservationCreateService;
    private final ReservationDeleteService reservationDeleteService;

    public ReservationController(ReservationService reservationService,
            ReservationCreateService reservationCreateService,
            ReservationDeleteService reservationDeleteService) {
        this.reservationService = reservationService;
        this.reservationCreateService = reservationCreateService;
        this.reservationDeleteService = reservationDeleteService;
    }

    @GetMapping
    public List<ReservationDTO> getReservations() {
        return reservationService.findAll();
    }

    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation(@Valid @RequestBody ReservationCreateDTO dto) {
        ReservationDTO saved = reservationCreateService.create(dto);
        return ResponseEntity.created(URI.create("/api/reservations/" + saved.uuid())).body(saved);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<ReservationDTO> getReservationById(@PathVariable Long uuid) {
        // BaseService.findByUuid returns VersionedDTO, we wrap it in ETag (though
        // Reservation doesn't support update yet, it's good practice)
        // Or if ReservationService just extends BaseService, findByUuid is there.
        // Wait, BaseService definitions: public VersionedDTO<DTO> findByUuid(long uuid)
        // So yes, we get VersionedDTO.
        VersionedDTO<ReservationDTO> versionedDto = reservationService.findByUuid(uuid);
        String eTag = "\"" + versionedDto.getVersion() + "\"";
        return ResponseEntity.ok().eTag(eTag).body(versionedDto.getDto());
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long uuid,
            @RequestHeader(value = "X-User-Uuid", required = false) Long userUuid) {
        reservationDeleteService.delete(uuid, userUuid);
        return ResponseEntity.noContent().build();
    }
}