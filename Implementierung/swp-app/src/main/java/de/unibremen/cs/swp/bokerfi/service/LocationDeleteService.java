package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Location;
import de.unibremen.cs.swp.bokerfi.persistence.LocationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import org.springframework.stereotype.Service;

@Service
public class LocationDeleteService extends BaseDeleteService<Location, LocationRepository> {

    public LocationDeleteService(LocationRepository repository) {
        super(repository);
    }
}
