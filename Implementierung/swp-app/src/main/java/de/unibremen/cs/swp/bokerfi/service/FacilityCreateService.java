package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class FacilityCreateService {

    private final FacilityRepository repository;
    private final FacilityMapper mapper;

    public FacilityCreateService(FacilityRepository repository, FacilityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public FacilityDTO createFacility(FacilityCreateDTO dto) {
        Facility facility = repository.save(mapper.toEntity(dto));
        log.info("Created facility with uuid {}", facility.getUuid());
        return mapper.toDto(facility);
    }
}
