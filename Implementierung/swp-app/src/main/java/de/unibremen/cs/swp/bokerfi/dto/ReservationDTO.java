package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

public record ReservationDTO(
                @JsonSerialize(using = ToStringSerializer.class) Long id,
                @JsonSerialize(using = ToStringSerializer.class) Long uuid,
                String start,
                String end,
                @JsonSerialize(using = ToStringSerializer.class) Long personUuid,
                @JsonSerialize(using = ToStringSerializer.class) Long facilityUuid) {
}
