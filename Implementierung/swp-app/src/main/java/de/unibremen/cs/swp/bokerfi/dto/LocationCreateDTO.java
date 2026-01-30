package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.NotBlank;

public record LocationCreateDTO(
        @NotBlank String name,
        @NotBlank String code
) {}