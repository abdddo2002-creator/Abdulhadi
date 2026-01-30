package de.unibremen.cs.swp.bokerfi.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordDTO(
                @JsonAlias({
                                "oldPassword", "old_password", "old" }) @NotBlank String oldPassword,
                @JsonAlias({ "newPassword", "new_password", "new" }) @NotBlank String newPassword) {
}
