package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.NotBlank;

public record AssetTypeCreateDTO(
                @NotBlank String name,
                String description) {
}
