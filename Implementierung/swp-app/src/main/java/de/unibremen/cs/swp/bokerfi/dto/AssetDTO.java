package de.unibremen.cs.swp.bokerfi.dto;

import de.unibremen.cs.swp.bokerfi.model.AssetStatus;

import java.time.LocalDate;
import java.util.List;

public record AssetDTO(
                long id,
                String name,
                long uuid,
                String inventoryNumber,
                LocalDate purchaseDate,
                LocalDate warrantyEnd,
                String condition,
                List<AssetAttributeDTO> attributes,
                AssetTypeDTO assetType,
                LocationDTO location,
                Long assignee,
                AssetStatus status) {
}
