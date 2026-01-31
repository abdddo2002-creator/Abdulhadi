package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.Size;

public record AssetTypeUpdateDTO(
        @Size(min = 1, max = 255) String name,
        String description) {
}
