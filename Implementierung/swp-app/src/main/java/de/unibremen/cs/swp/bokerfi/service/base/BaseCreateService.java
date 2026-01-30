package de.unibremen.cs.swp.bokerfi.service.base;

import de.unibremen.cs.swp.bokerfi.dto.AssetCreateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.DTOMapper;
import de.unibremen.cs.swp.bokerfi.model.Asset;
import de.unibremen.cs.swp.bokerfi.model.DBEntity;
import de.unibremen.cs.swp.bokerfi.persistence.BaseRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * E: Entitätstyp (z.B. Person)
 * CDTO: Create-DTO Typ (z.B. PersonCreateDTO)
 * RDTO: Response-DTO Typ (z.B. PersonDTO)
 * REPO: Repository Typ
 */
public abstract class BaseCreateService<E extends DBEntity, CDTO, RDTO, REPO extends BaseRepository<E>> {

    protected final REPO repository;
    protected final DTOMapper<E, CDTO> createMapper;
    protected final DTOMapper<E, RDTO> responseMapper;

    protected BaseCreateService(REPO repository, DTOMapper<E, CDTO> createMapper, DTOMapper<E, RDTO> responseMapper) {
        this.repository = repository;
        this.createMapper = createMapper;
        this.responseMapper = responseMapper;
    }

    // Das ist die TEMPLATE METHODE
    @Transactional
    public RDTO create(final CDTO createDto) {
        E entity = createMapper.toEntity(createDto);

        entity = beforeSave(entity); // Hook 1
        validate(entity, createDto); // Hook 2

        E saved = repository.save(entity);

        saved = afterSave(saved); // Hook 3

        return responseMapper.toDto(saved);
    }

    // Standard-Implementierungen (Hooks), können überschrieben werden
    protected E beforeSave(final E entity) {
        return entity;
    }

    protected void validate(E entity, CDTO createDto) {
        // Standardmäßig leer, Logik in Unterklasse
    }

    protected E afterSave(final E entity) {
        return entity;
    }

}