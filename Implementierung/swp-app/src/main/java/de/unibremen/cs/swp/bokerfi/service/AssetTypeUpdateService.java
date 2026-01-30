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
}
