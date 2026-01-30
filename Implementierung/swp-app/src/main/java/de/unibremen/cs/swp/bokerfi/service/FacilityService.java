package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import org.springframework.stereotype.Service;

@Service
public class FacilityService extends BaseService<Facility, FacilityDTO, FacilityRepository> {

    public FacilityService(FacilityRepository repository, FacilityMapper mapper) {
        super(repository, mapper);
    }

    @Override
    protected org.springframework.data.domain.Sort getDefaultSort() {
        return org.springframework.data.domain.Sort.by("name");
    }
}