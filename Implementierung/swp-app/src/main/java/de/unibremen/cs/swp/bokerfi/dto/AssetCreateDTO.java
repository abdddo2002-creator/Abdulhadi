package de.unibremen.cs.swp.bokerfi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

public record AssetCreateDTO(
        @NotBlank String name,
        String inventoryNumber,
        LocalDate purchaseDate,
        LocalDate warrantyEnd,
        String condition,
        List<AssetAttributeDTO> attributes,
        @Positive Long assetTypeUuid,
        @Positive Long locationUuid,
        @Positive Long assigneeUuid) {
}
