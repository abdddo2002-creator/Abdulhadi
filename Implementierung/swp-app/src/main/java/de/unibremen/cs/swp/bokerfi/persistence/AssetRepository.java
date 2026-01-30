package de.unibremen.cs.swp.bokerfi.persistence;

import de.unibremen.cs.swp.bokerfi.model.Asset;

import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssetRepository extends BaseRepository<Asset> {
    Optional<Asset> findByUuid(Long uuid);

    boolean existsByInventoryNumber(String inventoryNumber);
}
