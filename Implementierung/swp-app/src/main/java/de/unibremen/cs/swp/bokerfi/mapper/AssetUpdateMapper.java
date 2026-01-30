package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.AssetUpdateDTO;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AssetUpdateMapper extends DTOMapper<Asset, AssetUpdateDTO> {
    @Mapping(target = "location", ignore = true) // Handled in Service
    @Mapping(target = "assetType", ignore = true) // Handled in Service
    Asset applyUpdate(AssetUpdateDTO dto, @MappingTarget Asset entity);
}
