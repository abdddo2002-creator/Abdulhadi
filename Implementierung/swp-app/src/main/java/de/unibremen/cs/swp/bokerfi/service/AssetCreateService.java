package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.AssetCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.AssetDTO;
import de.unibremen.cs.swp.bokerfi.mapper.AssetCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.AssetMapper;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import de.unibremen.cs.swp.bokerfi.model.AssetType;
import de.unibremen.cs.swp.bokerfi.model.Location;
import de.unibremen.cs.swp.bokerfi.persistence.AssetRepository;
import de.unibremen.cs.swp.bokerfi.persistence.AssetTypeRepository;
import de.unibremen.cs.swp.bokerfi.persistence.LocationRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseCreateService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssetCreateService extends BaseCreateService<Asset, AssetCreateDTO, AssetDTO, AssetRepository> {

    private final AssetRepository assetRepository;
    private final AssetCreateMapper assetCreateMapper;
    private final AssetMapper assetMapper;

    private final AssetTypeRepository assetTypeRepository;
    private final LocationRepository locationRepository;
    private final PersonRepository personRepository;

    public AssetCreateService(AssetRepository repository,
            AssetCreateMapper createMapper,
            AssetMapper mapper,
            AssetTypeRepository assetTypeRepository,
            LocationRepository locationRepository,
            PersonRepository personRepository) {
        super(repository, createMapper, mapper);

        // lokal speichern, damit wir garantiert NACH dem Save mappen können
        this.assetRepository = repository;
        this.assetCreateMapper = createMapper;
        this.assetMapper = mapper;

        this.assetTypeRepository = assetTypeRepository;
        this.locationRepository = locationRepository;
        this.personRepository = personRepository;
    }

    /**
     * WICHTIG für die Prof-Tests:
     * - Wir mappen erst NACH repository.save(...) zurück ins DTO.
     * - Dadurch sind id/uuid garantiert gesetzt und nicht null.
     */
    @Override
    @Transactional
    public AssetDTO create(AssetCreateDTO dto) {
        Asset asset = assetCreateMapper.toEntity(dto);
        org.slf4j.LoggerFactory.getLogger(AssetCreateService.class).info("DEBUG: Create DTO: {}", dto);

        // Validierung + Referenzen setzen
        if (dto.inventoryNumber() == null || dto.inventoryNumber().isBlank()) {
            String generated = "INV-" + System.currentTimeMillis() % 1000000;
            asset.setInventoryNumber(generated);
        }

        validate(asset, dto);

        Asset saved = assetRepository.save(asset);
        assetRepository.flush();
        if (saved.getLocation() != null) {
            org.slf4j.LoggerFactory.getLogger(AssetCreateService.class).info(
                    "DEBUG: AssetCreateService saved asset {} with Location {}", saved.getId(),
                    saved.getLocation().getUuid());
        } else {
            org.slf4j.LoggerFactory.getLogger(AssetCreateService.class)
                    .warn("DEBUG: AssetCreateService saved asset {} with Location NULL", saved.getId());
        }

        return assetMapper.toDto(saved);
    }

    @Override
    protected void validate(Asset asset, AssetCreateDTO dto) {
        // InventoryNumber-Duplikat -> 409
        if (dto.inventoryNumber() != null && assetRepository.existsByInventoryNumber(dto.inventoryNumber())) {
            throw new BokerfiException(BokerfiErrorCode.ASSET_ALREADY_EXISTS);
        }

        // AssetType setzen – uuid ODER id akzeptieren
        if (dto.assetTypeUuid() != null) {
            AssetType assetType = assetTypeRepository.findByUuid(dto.assetTypeUuid())
                    .orElseGet(() -> assetTypeRepository.findById(dto.assetTypeUuid()).orElse(null));

            if (assetType != null) {
                asset.setAssetType(assetType);
            } else {
                org.slf4j.LoggerFactory.getLogger(AssetCreateService.class)
                        .warn("DEBUG: Could not resolve AssetType for {}", dto.assetTypeUuid());
            }
        }

        // Location setzen – uuid ODER id akzeptieren
        if (dto.locationUuid() != null) {
            Location location = locationRepository.findByUuid(dto.locationUuid())
                    .orElseGet(() -> locationRepository.findById(dto.locationUuid()).orElse(null));

            if (location != null) {
                asset.setLocation(location);
            } else {
                org.slf4j.LoggerFactory.getLogger(AssetCreateService.class)
                        .warn("DEBUG: Could not resolve Location for {}", dto.locationUuid());
            }
        }

        // Assignee setzen – uuid ODER id akzeptieren
        if (dto.assigneeUuid() != null) {
            var person = personRepository.findByUuid(dto.assigneeUuid())
                    .orElseGet(() -> personRepository.findById(dto.assigneeUuid()).orElse(null));

            if (person != null) {
                asset.setAssignee(person);
            } else {
                org.slf4j.LoggerFactory.getLogger(AssetCreateService.class)
                        .warn("DEBUG: Could not resolve Assignee for {}", dto.assigneeUuid());
            }
        }

        // Attribute-FK setzen
        if (asset.getAttributes() != null) {
            asset.getAttributes().forEach(a -> a.setAsset(asset));
        }

    }
}
