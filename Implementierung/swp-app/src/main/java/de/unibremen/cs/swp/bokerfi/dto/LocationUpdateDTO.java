package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.Size;

public record LocationUpdateDTO(
                @Size(min = 1, max = 255) String name,
                @Size(min = 1, max = 255) String code) {
}
