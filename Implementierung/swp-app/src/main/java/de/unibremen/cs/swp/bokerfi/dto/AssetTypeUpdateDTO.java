package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssetTypeUpdateDTO(
        @NotBlank @Size(min = 1, max = 255) String name) {
}
