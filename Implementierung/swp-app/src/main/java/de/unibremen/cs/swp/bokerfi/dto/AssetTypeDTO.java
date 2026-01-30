package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

public record AssetTypeDTO(
        @JsonSerialize(using = ToStringSerializer.class) Long id,
        String name,
        String description,
        @JsonSerialize(using = ToStringSerializer.class) Long uuid
) {}
