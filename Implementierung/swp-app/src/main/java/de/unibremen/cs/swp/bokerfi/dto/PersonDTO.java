package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

public record PersonDTO(
                @JsonSerialize(using = ToStringSerializer.class) long id,
                String firstName,
                String lastName,
                String email,
                @JsonSerialize(using = ToStringSerializer.class) long uuid,
                String role,
                java.util.List<String> roles,
                Boolean active) {
}
