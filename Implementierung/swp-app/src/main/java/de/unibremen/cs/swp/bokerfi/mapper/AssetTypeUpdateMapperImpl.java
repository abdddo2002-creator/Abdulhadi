package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.AssetTypeUpdateDTO;
import de.unibremen.cs.swp.bokerfi.model.AssetType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AssetTypeUpdateMapperImpl implements AssetTypeUpdateMapper {

    @Override
    public AssetTypeUpdateDTO toDto(AssetType source) {
        if (source == null)
            return null;
        return new AssetTypeUpdateDTO(source.getName(), source.getDescription());
    }

    @Override
    public List<AssetTypeUpdateDTO> toDtoList(List<AssetType> source) {
        if (source == null)
            return null;
        List<AssetTypeUpdateDTO> list = new ArrayList<>(source.size());
        for (AssetType assetType : source) {
            list.add(toDto(assetType));
        }
        return list;
    }

    @Override
    public AssetType toEntity(AssetTypeUpdateDTO dto) {
        if (dto == null)
            return null;
        AssetType assetType = new AssetType();
        assetType.setName(dto.name());
        assetType.setDescription(dto.description());
        return assetType;
    }

    @Override
    public AssetType applyUpdate(AssetTypeUpdateDTO dto, AssetType entity) {
        if (dto == null)
            return entity;
        if (dto.name() != null)
            entity.setName(dto.name());
        if (dto.description() != null)
            entity.setDescription(dto.description());
        return entity;
    }
}
