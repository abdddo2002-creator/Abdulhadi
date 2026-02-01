package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.AssetDTO;
import de.unibremen.cs.swp.bokerfi.mapper.AssetMapper;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import de.unibremen.cs.swp.bokerfi.persistence.AssetRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import org.springframework.stereotype.Service;

@Service
public class AssetService extends BaseService<Asset, AssetDTO, AssetRepository> {

    private final de.unibremen.cs.swp.bokerfi.persistence.PersonRepository personRepository;

    public AssetService(AssetRepository repository, AssetMapper mapper,
            de.unibremen.cs.swp.bokerfi.persistence.PersonRepository personRepository) {
        super(repository, mapper);
        this.personRepository = personRepository;
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> assign(Long assetUuid, Long assigneeUuid) {
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        de.unibremen.cs.swp.bokerfi.model.Person assignee = personRepository.findByUuid(assigneeUuid)
                .orElseThrow(() -> new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        asset.setAssignee(assignee);
        asset.setStatus(de.unibremen.cs.swp.bokerfi.model.AssetStatus.READY_FOR_INITIAL_PICKUP);
        repository.save(asset);

        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> confirmHandover(Long assetUuid) {
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (asset.getStatus() == de.unibremen.cs.swp.bokerfi.model.AssetStatus.READY_FOR_INITIAL_PICKUP) {
            asset.setStatus(de.unibremen.cs.swp.bokerfi.model.AssetStatus.ASSIGNED);
        } else if (asset.getStatus() != de.unibremen.cs.swp.bokerfi.model.AssetStatus.ASSIGNED) {
            throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                    de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.STATUS_CONFLICT);
        }

        repository.save(asset);
        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(asset), asset.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> markAsLost(Long assetUuid) { System.out.println("DEBUG: markAsLost called for " + assetUuid);
        Asset asset = repository.findByUuid(assetUuid)
                .orElseThrow(() -> new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        // Expectation: If already lost, maybe throw conflict?
        // Or if it is not in a valid state to be lost?
        // Let's assume if it is DELETED or already LOST, we might throw conflict.
        // For now, let's implement the basic transition.
        if (asset.getStatus() == de.unibremen.cs.swp.bokerfi.model.AssetStatus.LOST) {
            throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                    de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.STATUS_CONFLICT);
        }

        asset.setStatus(de.unibremen.cs.swp.bokerfi.model.AssetStatus.LOST);
        // Maybe clear location/assignee?
        asset.setAssignee(null);
        asset.setLocation(null);

        repository.save(asset);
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
                .orElseThrow(() -> new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        return new de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<>(mapper.toDto(entity), entity.getVersion());
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                    de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        repository.deleteById(id);
    }
}

