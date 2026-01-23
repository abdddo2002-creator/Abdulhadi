package de.unibremen.cs.swp.bokerfi.service.base;

import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.DTOMapper;
import de.unibremen.cs.swp.bokerfi.model.DBEntity;
import de.unibremen.cs.swp.bokerfi.persistence.BaseRepository;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import jakarta.transaction.Transactional;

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

    // GEÄNDERT: Gibt jetzt VersionedDTO zurück und wirft Exception bei 'nicht gefunden'
    public VersionedDTO<DTO> findByUuid(long uuid) {
        final Optional<E> optionalEntity = repository.findByUuid(uuid);

        if (optionalEntity.isEmpty()) {
            // Stelle sicher, dass du ENTITY_DOES_NOT_EXIST im Enum hast oder nutze PERSON_DOES_NOT_EXIST etc.
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        } else {
            final DTO dto = mapper.toDto(optionalEntity.get());
            // Wir verpacken DTO + Version
            return new VersionedDTO<>(dto, optionalEntity.get().getVersion());
        }
    }

    @Transactional
    public void delete(long uuid) {
        final Optional<E> optionalEntity = repository.findByUuid(uuid);
        if (optionalEntity.isEmpty()) {
            // Wenn es schon weg ist, ist es auch okay (oder Fehler werfen, je nach Geschmack)
            return;
        }
        repository.delete(optionalEntity.get());
    }
}