package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.AssetDTO;
import de.unibremen.cs.swp.bokerfi.dto.AssetUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.AssetMapper;
import de.unibremen.cs.swp.bokerfi.mapper.AssetUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import de.unibremen.cs.swp.bokerfi.model.AssetType;
import de.unibremen.cs.swp.bokerfi.model.Location;
import de.unibremen.cs.swp.bokerfi.persistence.AssetRepository;
import de.unibremen.cs.swp.bokerfi.persistence.AssetTypeRepository;
import de.unibremen.cs.swp.bokerfi.persistence.LocationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseUpdateService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;

@Service
@lombok.extern.slf4j.Slf4j
public class AssetUpdateService extends BaseUpdateService<Asset, AssetUpdateDTO, AssetDTO, AssetRepository> {

    private final AssetTypeRepository assetTypeRepository;
    private final LocationRepository locationRepository;
    private final de.unibremen.cs.swp.bokerfi.persistence.PersonRepository personRepository;

    public AssetUpdateService(AssetRepository repository,
            AssetUpdateMapper updateMapper,
            AssetMapper responseMapper,
            AssetTypeRepository assetTypeRepository,
            LocationRepository locationRepository,
            de.unibremen.cs.swp.bokerfi.persistence.PersonRepository personRepository) {
        super(repository, updateMapper, responseMapper);
        this.assetTypeRepository = assetTypeRepository;
        this.locationRepository = locationRepository;
        this.personRepository = personRepository;
    }

    @Override
    protected Asset beforeUpdate(Asset entity) {
        log.info("DEBUG: beforeUpdate - Asset {} Location: {}", entity.getId(),
                entity.getLocation() != null ? entity.getLocation().getUuid() : "null");
        return entity;
    }

    @Override
    protected Asset afterUpdate(Asset entity) {
        log.info("DEBUG: afterUpdate - Asset ID: {}, UUID: {}", entity.getId(), entity.getUuid());

        // 1. Force flush to write changes to DB
        repository.flush();

        // 2. Reload to ensure full state (including relationships)
        Asset loaded = repository.findById(entity.getId()).orElse(entity);
        log.info("DEBUG: Reloaded Asset ID: {}, UUID: {}, Version: {}, Location: {}",
                loaded.getId(),
                loaded.getUuid(),
                loaded.getVersion(),
                loaded.getLocation() != null ? loaded.getLocation().getUuid() : "null");

        return loaded;
    }

    @Override
    protected void validate(Asset entity, AssetUpdateDTO updateDto) {
        log.info("DEBUG: validate - Asset {} UpdateDTO LocationUUID: {}", entity.getId(), updateDto.locationUuid());
        if (updateDto.assetTypeUuid() != null) {
            AssetType assetType = assetTypeRepository.findByUuid(updateDto.assetTypeUuid())
                    .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
            entity.setAssetType(assetType);
        }

        if (updateDto.locationUuid() != null) {
            Location location = locationRepository.findByUuid(updateDto.locationUuid())
                    .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
            entity.setLocation(location);
        }

        if (updateDto.assigneeUuid() != null) {
            de.unibremen.cs.swp.bokerfi.model.Person person = personRepository.findByUuid(updateDto.assigneeUuid())
                    .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
            entity.setAssignee(person);
        }
    }
}
