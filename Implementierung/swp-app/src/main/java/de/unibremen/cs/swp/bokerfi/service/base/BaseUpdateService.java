package de.unibremen.cs.swp.bokerfi.service.base;

import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.DTOMapper;
import de.unibremen.cs.swp.bokerfi.model.DBEntity;
import de.unibremen.cs.swp.bokerfi.persistence.BaseRepository;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// E: Entity, UDTO: UpdateDTO, RDTO: ResponseDTO, REP: Repository
public abstract class BaseUpdateService<E extends DBEntity, UDTO, RDTO, REP extends BaseRepository<E>> {

    protected final REP repository;
    protected final DTOMapper<E, UDTO> updateMapper; // Mapper UpdateDTO -> Entity
    protected final DTOMapper<E, RDTO> responseMapper; // Mapper Entity -> ResponseDTO

    protected BaseUpdateService(REP repository, DTOMapper<E, UDTO> updateMapper, DTOMapper<E, RDTO> responseMapper) {
        this.repository = repository;
        this.updateMapper = updateMapper;
        this.responseMapper = responseMapper;
    }

    @Transactional
    public VersionedDTO<RDTO> applyUpdate(UDTO updateDTO, Long uuid, String ifMatchETag) {

        final Optional<E> optEntity = repository.findByUuid(uuid);
        if (optEntity.isEmpty()) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }

        E entity = optEntity.get();

        // 1. Version Check if Header is present
        // 1. Version Check if Header is present
        if (ifMatchETag != null && !ifMatchETag.isEmpty()) {
            try {
                // Remove quotes if present
                String versionString = ifMatchETag.replace("\"", "");
                final Long versionToCheck = Long.parseLong(versionString);

                if (!versionToCheck.equals(entity.getVersion())) {
                    throw new BokerfiException(BokerfiErrorCode.VERSION_CONFLICT);
                }
            } catch (NumberFormatException e) {
                // Invalid ETag format -> treat as precondition failed or just ignore/fail
                throw new BokerfiException(BokerfiErrorCode.VERSION_CONFLICT);
            }
        }

        return performUpdate(entity, updateDTO);
    }

    private VersionedDTO<RDTO> performUpdate(E entity, UDTO updateDTO) {
        // 3. Update durchführen (Template Pattern Hooks)
        entity = beforeUpdate(entity);

        // MapStruct update
        entity = updateMapper.applyUpdate(updateDTO, entity);

        validate(entity, updateDTO);

        E savedEntity = repository.save(entity);
        repository.flush();
        savedEntity = afterUpdate(savedEntity);

        // 4. Rückgabe mit NEUER Version (automatisch von JPA hochgezählt)
        return new VersionedDTO<>(responseMapper.toDto(savedEntity), savedEntity.getVersion());
    }

    // Hooks (Standardmäßig leer)
    protected E beforeUpdate(E entity) {
        return entity;
    }

    protected void validate(E entity, UDTO updateDto) {
    }

    protected E afterUpdate(E entity) {
        return entity;
    }
}