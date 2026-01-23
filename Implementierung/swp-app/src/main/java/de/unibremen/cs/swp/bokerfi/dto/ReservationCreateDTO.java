package de.unibremen.cs.swp.bokerfi.dto;

public record ReservationCreateDTO(
        String start,         // Format: "2026-01-22T08:00:00"
        String end,           // Format: "2026-01-22T08:45:00"
        Long personUuid,      // Die ID des Nutzers
        Long facilityUuid     // Die ID des Raums
) {}