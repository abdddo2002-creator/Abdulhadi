package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.LocationDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.LocationMapper;
import de.unibremen.cs.swp.bokerfi.model.Location;
import de.unibremen.cs.swp.bokerfi.persistence.LocationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;

@Service
public class LocationService extends BaseService<Location, LocationDTO, LocationRepository> {

    public LocationService(LocationRepository repository, LocationMapper mapper) {
        super(repository, mapper);
    }

    @Override
    protected org.springframework.data.domain.Sort getDefaultSort() {
        return org.springframework.data.domain.Sort.by("name");
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public java.util.List<LocationDTO> findAll(org.springframework.data.jpa.domain.Specification<Location> spec,
            org.springframework.data.domain.Pageable pageable) {
        return mapper.toDtoList(repository.findAll(spec, pageable).getContent());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public VersionedDTO<LocationDTO> findById(Long id) {
        Location entity = repository.findById(id)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        return new VersionedDTO<>(mapper.toDto(entity), entity.getVersion());
    }
}
