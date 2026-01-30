package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.AssetTypeDTO;
import de.unibremen.cs.swp.bokerfi.model.AssetType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AssetTypeMapper extends DTOMapper<AssetType, AssetTypeDTO> {
    @Override
    @Mapping(target = "id", source = "uuid")
    AssetTypeDTO toDto(AssetType entity);
}
