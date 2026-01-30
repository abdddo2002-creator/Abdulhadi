package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.AssetTypeUpdateDTO;
import de.unibremen.cs.swp.bokerfi.model.AssetType;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AssetTypeUpdateMapper extends DTOMapper<AssetType, AssetTypeUpdateDTO> {
    AssetType applyUpdate(AssetTypeUpdateDTO dto, @MappingTarget AssetType entity);
}
