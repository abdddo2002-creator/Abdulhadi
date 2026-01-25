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
    public void delete(long uuid) {
        System.out.println("BaseDeleteService: Versuche UUID zu löschen: " + uuid);

        final Optional<E> optionalEntity = repository.findByUuid(uuid);

        if (optionalEntity.isEmpty()) {
            System.err.println("BaseDeleteService: UUID nicht gefunden! " + uuid);
            // WICHTIG: Fehler werfen, damit das Frontend weiß, dass es schiefging
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }

        E entity = optionalEntity.get();

        // Hook für Prüfungen vor dem Löschen (z.B. letzter Admin)
        preDelete(entity);

        repository.delete(entity);
        repository.flush(); // Erzwingt das sofortige Schreiben in die DB

        System.out.println("BaseDeleteService: Erfolgreich gelöscht: " + uuid);
    }

    // Kann überschrieben werden
    protected void preDelete(E entity) {}
}