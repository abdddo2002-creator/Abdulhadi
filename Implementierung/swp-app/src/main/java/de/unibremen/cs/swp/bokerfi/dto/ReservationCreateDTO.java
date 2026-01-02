package de.unibremen.cs.swp.bokerfi.dto;

public record ReservationCreateDTO(
        String timeSlot,
        Long personUuid,
        Long facilityUuid
) {}