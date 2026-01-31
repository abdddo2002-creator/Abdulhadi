package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.AssetTypeCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.AssetTypeDTO;
import de.unibremen.cs.swp.bokerfi.mapper.AssetTypeCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.AssetTypeMapper;
import de.unibremen.cs.swp.bokerfi.model.AssetType;
import de.unibremen.cs.swp.bokerfi.persistence.AssetTypeRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseCreateService;
import org.springframework.stereotype.Service;

@Service
public class AssetTypeCreateService
        extends BaseCreateService<AssetType, AssetTypeCreateDTO, AssetTypeDTO, AssetTypeRepository> {

    public AssetTypeCreateService(AssetTypeRepository repository,
            AssetTypeCreateMapper createMapper,
            AssetTypeMapper mapper) {
        super(repository, createMapper, mapper);
    }

    @Override
    protected void validate(AssetType entity, AssetTypeCreateDTO createDto) {
        if (repository.existsByName(createDto.name())) {
            throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                    de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ASSET_TYPE_ALREADY_EXISTS);
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    public synchronized AssetTypeDTO create(AssetTypeCreateDTO createDto) {
        AssetTypeDTO dto = super.create(createDto);
        repository.flush();
        return dto;
    }
}
