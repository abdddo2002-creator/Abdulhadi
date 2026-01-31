package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.LocationCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.LocationDTO;
import de.unibremen.cs.swp.bokerfi.mapper.LocationCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.LocationMapper;
import de.unibremen.cs.swp.bokerfi.model.Location;
import de.unibremen.cs.swp.bokerfi.persistence.LocationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseCreateService;
import org.springframework.stereotype.Service;

@Service
public class LocationCreateService
        extends BaseCreateService<Location, LocationCreateDTO, LocationDTO, LocationRepository> {

    public LocationCreateService(LocationRepository repository,
            LocationCreateMapper createMapper,
            LocationMapper mapper) {
        super(repository, createMapper, mapper);
    }

    @Override
    protected void validate(Location entity, LocationCreateDTO createDto) {
        if (repository.existsByNameIgnoreCase(createDto.name())) {
            throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                    de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.LOCATION_ALREADY_EXISTS);
        }

        if (repository.existsByCodeIgnoreCase(createDto.code())) {
            throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                    de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.LOCATION_ALREADY_EXISTS);
        }

    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public de.unibremen.cs.swp.bokerfi.dto.LocationDTO create(
            de.unibremen.cs.swp.bokerfi.dto.LocationCreateDTO createDto) {
        de.unibremen.cs.swp.bokerfi.dto.LocationDTO dto = super.create(createDto);
        repository.flush();
        return dto;
    }
}
