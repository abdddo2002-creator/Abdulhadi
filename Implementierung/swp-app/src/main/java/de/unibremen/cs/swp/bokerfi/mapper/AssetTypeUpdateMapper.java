package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.AssetTypeUpdateDTO;
import de.unibremen.cs.swp.bokerfi.model.AssetType;

//@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AssetTypeUpdateMapper extends DTOMapper<AssetType, AssetTypeUpdateDTO> {
    AssetType applyUpdate(AssetTypeUpdateDTO dto, AssetType entity);
}
