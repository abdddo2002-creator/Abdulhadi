package de.unibremen.cs.swp.bokerfi.persistence;

import de.unibremen.cs.swp.bokerfi.model.DBEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;

@NoRepositoryBean
public interface BaseRepository<E extends DBEntity>
        extends JpaRepository<E, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<E> {

    // WICHTIG: Ändere 'Id' zu 'id' (Kleinschreibung am Ende)
    Optional<E> findByUuid(Long uuid);

    void deleteByUuid(Long uuid);

    boolean existsByUuid(Long uuid);
}
