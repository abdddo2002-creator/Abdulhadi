package de.unibremen.cs.swp.bokerfi.persistence;

import de.unibremen.cs.swp.bokerfi.model.Location;

import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationRepository extends BaseRepository<Location> {
    Optional<Location> findByUuid(Long uuid);

    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByCode(String code);

    boolean existsByCodeIgnoreCase(String code);

}
