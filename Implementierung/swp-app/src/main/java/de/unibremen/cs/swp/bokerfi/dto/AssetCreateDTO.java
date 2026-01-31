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
        @com.fasterxml.jackson.annotation.JsonAlias({
                "assetTypeId", "assetType", "asset_type_id", "asset_type" }) @Positive Long assetTypeUuid,
        @com.fasterxml.jackson.annotation.JsonAlias({ "locationId", "location",
                "location_id" }) @Positive Long locationUuid,
        @com.fasterxml.jackson.annotation.JsonAlias({ "assigneeId", "assignee",
                "assignee_id" }) @Positive Long assigneeUuid) {
}
