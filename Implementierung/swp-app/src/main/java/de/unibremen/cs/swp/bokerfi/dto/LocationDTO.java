package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

public record LocationDTO(
                @JsonSerialize(using = ToStringSerializer.class) Long id, // = entity.uuid
                String name,
                String code,
                @JsonSerialize(using = ToStringSerializer.class) Long uuid) {
}
