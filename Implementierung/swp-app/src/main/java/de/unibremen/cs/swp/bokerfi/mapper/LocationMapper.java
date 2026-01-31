package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.LocationDTO;
import de.unibremen.cs.swp.bokerfi.model.Location;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LocationMapper extends DTOMapper<Location, LocationDTO> {

    @Override
    @Mapping(source = "uuid", target = "id")
    @Mapping(source = "uuid", target = "uuid")
    LocationDTO toDto(Location entity);

    @Override
    @Mapping(source = "id", target = "uuid")
    @Mapping(target = "version", ignore = true)
    Location toEntity(LocationDTO dto);
}
