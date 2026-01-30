package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.LocationDTO;
import de.unibremen.cs.swp.bokerfi.dto.LocationUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.LocationMapper;
import de.unibremen.cs.swp.bokerfi.mapper.LocationUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.Location;
import de.unibremen.cs.swp.bokerfi.persistence.LocationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseUpdateService;
import org.springframework.stereotype.Service;

@Service
public class LocationUpdateService
        extends BaseUpdateService<Location, LocationUpdateDTO, LocationDTO, LocationRepository> {

    public LocationUpdateService(LocationRepository repository,
            LocationUpdateMapper updateMapper,
            LocationMapper responseMapper) {
        super(repository, updateMapper, responseMapper);
    }

    @Override
    protected void validate(Location entity, LocationUpdateDTO updateDto) {
        if (updateDto.name() != null && !updateDto.name().equals(entity.getName())) {
            if (repository.existsByName(updateDto.name())) {
                throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.LOCATION_ALREADY_EXISTS);
            }
        }
        if (updateDto.code() != null && !updateDto.code().equals(entity.getCode())) {
            if (repository.existsByCode(updateDto.code())) {
                throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.LOCATION_ALREADY_EXISTS);
            }
        }
    }
}
