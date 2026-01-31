package de.unibremen.cs.swp.bokerfi.persistence;

import de.unibremen.cs.swp.bokerfi.model.AssetType;

import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssetTypeRepository extends BaseRepository<AssetType> {
    Optional<AssetType> findByUuid(Long uuid);

    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);
}
