package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

public record FacilityDTO(
                @JsonSerialize(using = ToStringSerializer.class) long id,
                String name,
                @JsonSerialize(using = ToStringSerializer.class) long uuid) {
}