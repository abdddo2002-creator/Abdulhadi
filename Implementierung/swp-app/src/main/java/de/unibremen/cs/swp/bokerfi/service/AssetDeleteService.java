package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Asset;
import de.unibremen.cs.swp.bokerfi.persistence.AssetRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import org.springframework.stereotype.Service;

@Service
public class AssetDeleteService extends BaseDeleteService<Asset, AssetRepository> {

    public AssetDeleteService(AssetRepository repository) {
        super(repository);
    }
}
