package de.unibremen.cs.swp.bokerfi.dto;

import java.time.LocalDateTime;

public record ReservationDTO(
        Long uuid,
        String start,
        String end,
        Long personUuid,     
        Long facilityUuid
) {}

