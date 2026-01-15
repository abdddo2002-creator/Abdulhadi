package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FacilityCreateMapper extends DTOMapper<Facility, FacilityCreateDTO> {
    // Leer lassen, erbt alles vom DTOMapper
}