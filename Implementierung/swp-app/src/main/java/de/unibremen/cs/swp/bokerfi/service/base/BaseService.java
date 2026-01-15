package de.unibremen.cs.swp.bokerfi.service.base;

import de.unibremen.cs.swp.bokerfi.mapper.DTOMapper;
import de.unibremen.cs.swp.bokerfi.model.DBEntity;
import de.unibremen.cs.swp.bokerfi.persistence.BaseRepository;
import java.util.List;
import java.util.Optional;

public abstract class BaseService<E extends DBEntity, DTO, REP extends BaseRepository<E>> {

    protected final REP repository;
    protected final DTOMapper<E, DTO> mapper;

    protected BaseService(REP repository, DTOMapper<E, DTO> mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<DTO> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    public Optional<DTO> findByUuid(long uuid) {
        return repository.findByUuid(uuid).map(mapper::toDto);
    }
}
