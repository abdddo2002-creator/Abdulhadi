package de.unibremen.cs.swp.bokerfi.dto;

import java.time.LocalDate;
import java.util.List;

public record AssetCreateDTO(
        // KEIN @NotBlank mehr
        String name,
        String inventoryNumber,
        LocalDate purchaseDate,
        LocalDate warrantyEnd,
        String condition,
        List<AssetAttributeDTO> attributes,

        @com.fasterxml.jackson.annotation.JsonAlias({
                "assetTypeId", "assetType", "asset_type_id", "asset_type"
        })
        Long assetTypeUuid,

        @com.fasterxml.jackson.annotation.JsonAlias({
                "locationId", "location", "location_id"
        })
        Long locationUuid,

        @com.fasterxml.jackson.annotation.JsonAlias({
                "assigneeId", "assignee", "assignee_id"
        })
        Long assigneeUuid
) {}
