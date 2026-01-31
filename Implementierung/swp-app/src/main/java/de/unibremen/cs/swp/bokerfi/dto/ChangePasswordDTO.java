package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordDTO(
        @NotBlank
        @JsonProperty("currentPassword") // <- Mappt JSON-Feldname auf oldPassword
        String oldPassword,

        @NotBlank
        String newPassword,

        @NotBlank
        String confirmPassword
) {}