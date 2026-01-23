package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.ReservationCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.ReservationDTO;
import de.unibremen.cs.swp.bokerfi.service.ReservationCreateService;
import de.unibremen.cs.swp.bokerfi.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final ReservationCreateService reservationCreateService;

    public ReservationController(ReservationService reservationService, ReservationCreateService reservationCreateService) {
        this.reservationService = reservationService;
        this.reservationCreateService = reservationCreateService;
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
}