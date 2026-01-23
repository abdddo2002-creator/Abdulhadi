package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import org.springframework.stereotype.Service;

@Service
public class FacilityDeleteService extends BaseDeleteService<Facility, FacilityRepository> {

    public FacilityDeleteService(FacilityRepository repository) {
        super(repository);
    }
    // Keine spezielle preDelete Logik nötig -> Einfach leer lassen
}