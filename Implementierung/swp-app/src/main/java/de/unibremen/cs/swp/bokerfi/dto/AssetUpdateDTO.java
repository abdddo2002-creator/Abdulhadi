package de.unibremen.cs.swp.bokerfi.dto;

import de.unibremen.cs.swp.bokerfi.model.AssetStatus;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AssetUpdateDTO(
                @Size(min = 1, max = 255) String name,
                @Size(min = 1, max = 255) String inventoryNumber,
                AssetStatus status,
                @com.fasterxml.jackson.annotation.JsonAlias({
                                "locationId", "location", "location_id"
                }) @Positive Long locationUuid,
                @com.fasterxml.jackson.annotation.JsonAlias({
                                "assetTypeId", "assetType", "type", "asset_type_id"
                }) @Positive Long assetTypeUuid,
                @com.fasterxml.jackson.annotation.JsonAlias({
                                "assigneeId", "assignee", "assignee_id" }) @Positive Long assigneeUuid) {
}
