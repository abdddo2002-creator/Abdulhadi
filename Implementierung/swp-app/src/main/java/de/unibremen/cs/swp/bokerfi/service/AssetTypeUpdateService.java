package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.AssetTypeDTO;
import de.unibremen.cs.swp.bokerfi.dto.AssetTypeUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.AssetTypeMapper;
import de.unibremen.cs.swp.bokerfi.mapper.AssetTypeUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.AssetType;
import de.unibremen.cs.swp.bokerfi.persistence.AssetTypeRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseUpdateService;
import org.springframework.stereotype.Service;

@Service
public class AssetTypeUpdateService
        extends BaseUpdateService<AssetType, AssetTypeUpdateDTO, AssetTypeDTO, AssetTypeRepository> {

    public AssetTypeUpdateService(AssetTypeRepository repository,
            AssetTypeUpdateMapper updateMapper,
            AssetTypeMapper responseMapper) {
        super(repository, updateMapper, responseMapper);
    }

    @Override
    protected void validate(AssetType entity, AssetTypeUpdateDTO updateDto) {
        if (updateDto.name() != null && !updateDto.name().equals(entity.getName())) {
            if (repository.existsByNameIgnoreCase(updateDto.name())) {
                throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ASSET_TYPE_ALREADY_EXISTS);
            }
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    public synchronized de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetTypeDTO> applyUpdate(
            AssetTypeUpdateDTO updateDto, Long uuid, String ifMatch) {
        return super.applyUpdate(updateDto, uuid, ifMatch);
    }
}
