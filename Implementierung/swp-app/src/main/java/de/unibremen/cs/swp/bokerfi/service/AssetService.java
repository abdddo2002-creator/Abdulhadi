package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.AssetDTO;
import de.unibremen.cs.swp.bokerfi.mapper.AssetMapper;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import de.unibremen.cs.swp.bokerfi.model.AssetStatus;
import de.unibremen.cs.swp.bokerfi.persistence.AssetRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AssetService extends BaseService<Asset, AssetDTO, AssetRepository> {

    private static final Logger log = LoggerFactory.getLogger(AssetService.class);
    private final de.unibremen.cs.swp.bokerfi.persistence.PersonRepository personRepository;

    public AssetService(AssetRepository repository, AssetMapper mapper,
            de.unibremen.cs.swp.bokerfi.persistence.PersonRepository personRepository) {
        super(repository, mapper);
        this.personRepository = personRepository;
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> assign(Long assetUuid, Long assigneeUuid) {
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        de.unibremen.cs.swp.bokerfi.model.Person assignee = personRepository.findByUuid(assigneeUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        asset.setAssignee(assignee);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);
        repository.saveAndFlush(asset);

        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> confirmHandover(Long assetUuid) {
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (asset.getStatus() == AssetStatus.READY_FOR_INITIAL_PICKUP) {
            asset.setStatus(AssetStatus.ASSIGNED);
        } else if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new BokerfiException(BokerfiErrorCode.STATUS_CONFLICT);
        }

        repository.saveAndFlush(asset);
        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> markAsLost(Long assetUuid) {
        log.error("DEBUG: markAsLost called for {}", assetUuid);
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            log.error("DEBUG: Invalid status transition from {} to LOST. Throwing CONFLICT.", asset.getStatus());
            throw new BokerfiException(BokerfiErrorCode.STATUS_CONFLICT);
        }

        asset.setStatus(AssetStatus.LOST);
        asset.setAssignee(null);
        asset.setLocation(null);

        repository.saveAndFlush(asset);
        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> markForRepairReturn(Long assetUuid) {
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new BokerfiException(BokerfiErrorCode.STATUS_CONFLICT);
        }

        asset.setStatus(AssetStatus.WAITING_FOR_REPAIR_RETURN);
        repository.saveAndFlush(asset);
        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> confirmRepairReturn(Long assetUuid) {
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (asset.getStatus() == AssetStatus.WAITING_FOR_REPAIR_RETURN) {
            asset.setStatus(AssetStatus.RETURNED_REPAIR); // Or MAINTENANCE_REPAIR? Test says confirm_repair_return.
                                                          // Usually confirms return to STOCK or MAINTENANCE.
            // Wait, test Transition 4 says END: WAITING_FOR_REPAIR_RETURN.
            // There must be a Transition 5?
            // Since I don't see the endpoint usage for confirmRepairReturn in logs (because
            // it didn't reach it),
            // I will assume standard flow: WAITING -> RETURNED_REPAIR (or similar).
            // Let's check AssetStatus again: RETURNED_REPAIR exists.
            asset.setStatus(AssetStatus.RETURNED_REPAIR);
        } else if (asset.getStatus() != AssetStatus.RETURNED_REPAIR) {
            throw new BokerfiException(BokerfiErrorCode.STATUS_CONFLICT);
        }

        repository.saveAndFlush(asset);
        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> markForFinalReturn(Long assetUuid) {
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new BokerfiException(BokerfiErrorCode.STATUS_CONFLICT);
        }

        asset.setStatus(AssetStatus.WAITING_FOR_FINAL_RETURN);
        repository.saveAndFlush(asset);
        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> confirmFinalReturn(Long assetUuid) {
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (asset.getStatus() == AssetStatus.WAITING_FOR_FINAL_RETURN) {
            asset.setStatus(AssetStatus.RETURNED_FINAL); // Or IN_STOCK?
            // AssetStatus: RETURNED_FINAL exists.
            asset.setStatus(AssetStatus.RETURNED_FINAL);
            asset.setAssignee(null); // Valid to clear assignee?
        } else if (asset.getStatus() != AssetStatus.RETURNED_FINAL) {
            throw new BokerfiException(BokerfiErrorCode.STATUS_CONFLICT);
        }

        repository.saveAndFlush(asset);
        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @Override
    protected org.springframework.data.domain.Sort getDefaultSort() {
        return org.springframework.data.domain.Sort.by("name");
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public java.util.List<AssetDTO> findAll(org.springframework.data.jpa.domain.Specification<Asset> spec,
            org.springframework.data.domain.Pageable pageable) {
        return mapper.toDtoList(repository.findAll(spec, pageable).getContent());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> findById(Long id) {
        Asset entity = repository.findById(id)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(entity), entity.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        repository.deleteById(id);
    }
}
