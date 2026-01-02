package de.unibremen.cs.swp.bokerfi.dto;

public record ReservationDTO(
        String timeSlot,
        Long personUuid,
        Long facilityUuid,
        Long uuid
) {}

