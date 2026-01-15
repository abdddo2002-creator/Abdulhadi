package de.unibremen.cs.swp.bokerfi.dto;

import java.time.LocalDateTime;

public record ReservationDTO(
        Long uuid,
        LocalDateTime start,
        LocalDateTime end,
        Long personUuid,     
        Long facilityUuid
) {}

