package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.FacilityUpdateDTO;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FacilityUpdateMapper extends DTOMapper<Facility, FacilityUpdateDTO> {
    Facility applyUpdate(FacilityUpdateDTO dto, @MappingTarget Facility entity);
}
