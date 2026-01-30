package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.LocationUpdateDTO;
import de.unibremen.cs.swp.bokerfi.model.Location;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LocationUpdateMapper extends DTOMapper<Location, LocationUpdateDTO> {
    Location applyUpdate(LocationUpdateDTO dto, @MappingTarget Location entity);
}
