package de.unibremen.cs.swp.bokerfi.service.base;

import de.unibremen.cs.swp.bokerfi.model.DBEntity;
import de.unibremen.cs.swp.bokerfi.persistence.BaseRepository;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public abstract class BaseDeleteService<E extends DBEntity, REP extends BaseRepository<E>> {

    protected final REP repository;

    protected BaseDeleteService(REP repository) {
        this.repository = repository;
    }

    @Transactional
    public void delete(Long uuid) {
        // 1. Suchen
        E entity = repository.findByUuid(uuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        // 2. Spezial-Logik prüfen (Hook für Unterklassen)
        preDelete(entity);

        // 3. Löschen
        repository.delete(entity);
    }

    /**
     * Kann von Unterklassen überschrieben werden, um Prüfungen VOR dem Löschen durchzuführen.
     * (z.B. "Darf dieser Admin gelöscht werden?")
     */
    protected void preDelete(E entity) {
        // Standardmäßig nichts tun
    }
}