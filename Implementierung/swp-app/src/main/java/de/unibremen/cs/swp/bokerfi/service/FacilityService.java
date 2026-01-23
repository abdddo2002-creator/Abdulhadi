package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;

@Service
public class FacilityService extends BaseService<Facility, FacilityDTO, FacilityRepository> {

    public FacilityService(FacilityRepository repository, FacilityMapper mapper) {
        super(repository, mapper);
    }

    public FacilityDTO update(Long uuid, FacilityCreateDTO dto) {
        Facility facility = repository.findByUuid(uuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.FACILITY_DOES_NOT_EXIST));

        facility.setName(dto.name());
        // Version update passiert automatisch durch JPA/Hibernate
        Facility saved = repository.save(facility);
        return mapper.toDto(saved);
    }

    // findAll() und findByUuid() sind automatisch da!
}