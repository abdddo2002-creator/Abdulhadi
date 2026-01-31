package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.LocationDTO;
import de.unibremen.cs.swp.bokerfi.dto.LocationUpdateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.LocationMapper;
import de.unibremen.cs.swp.bokerfi.mapper.LocationUpdateMapper;
import de.unibremen.cs.swp.bokerfi.model.Location;
import de.unibremen.cs.swp.bokerfi.persistence.LocationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseUpdateService;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class LocationUpdateService
        extends BaseUpdateService<Location, LocationUpdateDTO, LocationDTO, LocationRepository> {

    private static final Logger log = LoggerFactory.getLogger(LocationUpdateService.class);

    public LocationUpdateService(LocationRepository repository,
            LocationUpdateMapper updateMapper,
            LocationMapper responseMapper) {
        super(repository, updateMapper, responseMapper);
    }

    @Override
    protected void validate(Location entity, LocationUpdateDTO updateDto) {
        if (updateDto.name() != null && !updateDto.name().equals(entity.getName())) {
            log.info("DEBUG: Validating Location Name update: {} (Old: {})", updateDto.name(), entity.getName());
            boolean exists = repository.existsByNameIgnoreCase(updateDto.name());
            log.info("DEBUG: Exists? {}", exists);
            if (exists) {
                throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.LOCATION_ALREADY_EXISTS);
            }
        }
        if (updateDto.code() != null && !updateDto.code().equals(entity.getCode())) {
            if (repository.existsByCodeIgnoreCase(updateDto.code())) {
                throw new de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException(
                        de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode.LOCATION_ALREADY_EXISTS);
            }
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    public synchronized de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<LocationDTO> applyUpdate(
            LocationUpdateDTO updateDto, Long uuid, String ifMatch) {
        return super.applyUpdate(updateDto, uuid, ifMatch);
    }
}
