package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseCreateService;
import org.springframework.stereotype.Service;

@Service
public class FacilityCreateService extends BaseCreateService<Facility, FacilityCreateDTO, FacilityDTO, FacilityRepository> {

    public FacilityCreateService(FacilityRepository repository,
                                 FacilityCreateMapper createMapper,
                                 FacilityMapper responseMapper) {
        super(repository, createMapper, responseMapper);
    }

    // Die Methode create() wird geerbt.
    // Falls es Validierung gebraucht wird (z.B. prüfen, ob Raumname schon existiert),

}