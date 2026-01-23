package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

public record FacilityDTO(
        String name,

        // WICHTIG: Das hier verhindert den ID-Fehler!
        @JsonSerialize(using = ToStringSerializer.class)
        long uuid
) {}