package de.unibremen.cs.swp.bokerfi.dto;

import de.unibremen.cs.swp.bokerfi.model.AssetStatus;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AssetUpdateDTO(
        @Size(min = 1, max = 255) String name,
        @Size(min = 1, max = 255) String inventoryNumber,
        AssetStatus status,
        @Positive Long locationUuid,
        @Positive Long assetTypeUuid,
        @Positive Long assigneeUuid) {
}
