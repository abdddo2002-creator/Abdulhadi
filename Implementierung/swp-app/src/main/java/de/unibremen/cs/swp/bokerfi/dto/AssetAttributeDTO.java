package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.NotBlank;

public record AssetAttributeDTO(
        Long id,
        @NotBlank String key,
        @NotBlank String value) {
}
