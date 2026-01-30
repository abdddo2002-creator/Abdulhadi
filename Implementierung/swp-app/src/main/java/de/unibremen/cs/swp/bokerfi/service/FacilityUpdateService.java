package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityMapper;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseUpdateService;
import org.springframework.stereotype.Service;

@Service
public class FacilityUpdateService
        extends BaseUpdateService<Facility, FacilityUpdateDTO, FacilityDTO, FacilityRepository> {

    public FacilityUpdateService(FacilityRepository repository,
            FacilityUpdateMapper updateMapper,
            FacilityMapper responseMapper) {
        super(repository, updateMapper, responseMapper);
    }
}
