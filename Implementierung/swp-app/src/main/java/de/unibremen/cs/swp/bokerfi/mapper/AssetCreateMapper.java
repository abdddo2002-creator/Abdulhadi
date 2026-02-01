package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.AssetCreateDTO;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { AssetAttributeMapper.class })
public interface AssetCreateMapper extends DTOMapper<Asset, AssetCreateDTO> {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "status", constant = "IN_STOCK")
    @Mapping(target = "assetType", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    Asset toEntity(AssetCreateDTO dto);

    @Mapping(source = "location.uuid", target = "locationUuid")
    @Mapping(source = "assetType.uuid", target = "assetTypeUuid")
    @Mapping(target = "assigneeUuid", ignore = true)
    AssetCreateDTO toDto(Asset entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "assetType", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    Asset applyUpdate(AssetCreateDTO dto, @org.mapstruct.MappingTarget Asset entity);
}
