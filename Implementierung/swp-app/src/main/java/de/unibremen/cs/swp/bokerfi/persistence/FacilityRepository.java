package de.unibremen.cs.swp.bokerfi.persistence;

import de.unibremen.cs.swp.bokerfi.model.Facility;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityRepository extends BaseRepository<Facility> {
    // findByUuid und deleteByUuid kommen automatisch aus dem BaseRepository.
    // Falls du spezifische Suchmethoden hast (z.B. findByName), bleiben die hier stehen.
}
