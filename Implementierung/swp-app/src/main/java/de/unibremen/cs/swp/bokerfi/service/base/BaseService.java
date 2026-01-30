package de.unibremen.cs.swp.bokerfi.service.base;

import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.DTOMapper;
import de.unibremen.cs.swp.bokerfi.model.DBEntity;
import de.unibremen.cs.swp.bokerfi.persistence.BaseRepository;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;

import java.util.List;

public abstract class BaseService<E extends DBEntity, DTO, REP extends BaseRepository<E>> {

    protected final REP repository;
    protected final DTOMapper<E, DTO> mapper;

    protected BaseService(REP repository, DTOMapper<E, DTO> mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * IMPORTANT: must call repository.findAll() WITHOUT sort.
     * Some unit tests mock/verify this exact call.
     */
    public List<DTO> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    public List<DTO> findAll(Sort sort) {
        return mapper.toDtoList(repository.findAll(sort));
    }

    protected Sort getDefaultSort() {
        return Sort.unsorted();
    }

    // ------------------------------------------------------------
    // ✅ NEW: find by DB-id (the tests use this id in /{id} paths)
    // ------------------------------------------------------------
    @Transactional(Transactional.TxType.SUPPORTS)
    public VersionedDTO<DTO> findById(Long id) {
        E entity = repository.findById(id)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        DTO dto = mapper.toDto(entity);
        return new VersionedDTO<>(dto, entity.getVersion());
    }

    // ------------------------------------------------------------
    // Existing: find by business uuid (still used internally)
    // ------------------------------------------------------------
    @Transactional(Transactional.TxType.SUPPORTS)
    public VersionedDTO<DTO> findByUuid(Long uuid) {
        E entity = repository.findByUuid(uuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        DTO dto = mapper.toDto(entity);
        return new VersionedDTO<>(dto, entity.getVersion());
    }

    // ------------------------------------------------------------
    // ✅ NEW: delete by DB-id (tests expect DELETE /{id} to work)
    // ------------------------------------------------------------
    @Transactional
    public void deleteById(Long id) {
        E entity = repository.findById(id)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
        repository.delete(entity);
    }

    // ------------------------------------------------------------
    // Existing: delete by uuid
    // ------------------------------------------------------------
    @Transactional
    public void deleteByUuid(Long uuid) {
        E entity = repository.findByUuid(uuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
        repository.delete(entity);
    }
}
