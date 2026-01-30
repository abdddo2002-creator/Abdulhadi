package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.AssetAttributeDTO;
import de.unibremen.cs.swp.bokerfi.model.AssetAttribute;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AssetAttributeMapper extends DTOMapper<AssetAttribute, AssetAttributeDTO> {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "asset", ignore = true)
    AssetAttribute toEntity(AssetAttributeDTO dto);

    AssetAttributeDTO toDto(AssetAttribute entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "asset", ignore = true)
    AssetAttribute applyUpdate(AssetAttributeDTO dto, @MappingTarget AssetAttribute entity);
}
