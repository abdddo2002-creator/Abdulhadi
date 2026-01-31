package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.AssetDTO;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = { AssetTypeMapper.class, LocationMapper.class, AssetAttributeMapper.class,
        PersonMapper.class }, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AssetMapper extends DTOMapper<Asset, AssetDTO> {

    @Mapping(target = "uuid", source = "uuid")
    @Mapping(target = "id", source = "uuid")
    @Mapping(target = "location", source = "location")
    @Mapping(target = "assignee", expression = "java(entity.getAssignee() != null ? entity.getAssignee().getUuid() : null)")
    AssetDTO toDto(Asset entity);

    // dto -> entity nutzen wir für Updates i.d.R. nicht 1:1, aber lassen es sauber:
    @Mapping(target = "id", ignore = true) // DB-ID niemals aus DTO setzen
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "assetType", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    Asset toEntity(AssetDTO dto);

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "assetType", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    Asset applyUpdate(AssetDTO source, @MappingTarget Asset target);
}
