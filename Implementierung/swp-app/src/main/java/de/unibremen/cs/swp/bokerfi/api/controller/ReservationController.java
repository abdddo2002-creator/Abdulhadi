package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.ReservationCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.ReservationDTO;
import de.unibremen.cs.swp.bokerfi.service.ReservationCreateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    private final ReservationCreateService service;

    public ReservationController(ReservationCreateService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation(
            @RequestBody ReservationCreateDTO dto) {

        ReservationDTO result = service.createReservation(dto);
        return ResponseEntity.ok(result);
    }

}
