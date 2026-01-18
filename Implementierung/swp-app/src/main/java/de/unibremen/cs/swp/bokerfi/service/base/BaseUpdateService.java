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
    protected final DTOMapper<E, UDTO> updateMapper;  // Mapper UpdateDTO -> Entity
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

        // 1. Version aus dem ETag String parsen (Anführungszeichen entfernen)
        // Wenn kein Header gesendet wurde (ifMatchETag ist null), könnte man hier abbrechen oder "0" annehmen.
        // Für die Übung gehen wir davon aus, dass der Header da ist.
        final Long versionToCheck = Long.parseLong(ifMatchETag.replace("\"", ""));

        E entity = optEntity.get();

        // 2. Versions-Check
        if (!versionToCheck.equals(entity.getVersion())) {
            throw new BokerfiException(BokerfiErrorCode.VERSION_CONFLICT);
        }

        // 3. Update durchführen (Template Pattern Hooks)
        entity = beforeUpdate(entity);

        // MapStruct update
        entity = updateMapper.applyUpdate(updateDTO, entity);

        validate(entity, updateDTO);

        E savedEntity = repository.save(entity);
        savedEntity = afterUpdate(savedEntity);

        // 4. Rückgabe mit NEUER Version (automatisch von JPA hochgezählt)
        return new VersionedDTO<>(responseMapper.toDto(savedEntity), savedEntity.getVersion());
    }

    // Hooks (Standardmäßig leer)
    protected E beforeUpdate(E entity) { return entity; }
    protected void validate(E entity, UDTO updateDto) { }
    protected E afterUpdate(E entity) { return entity; }
}