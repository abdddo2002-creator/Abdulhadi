package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.model.Person;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PersonCreateMapper extends DTOMapper<Person, PersonCreateDTO> {
    // Auch hier leer oder mit spezifischen Mappings, falls nötig.
    @Mapping(target = "passwordHash", source = "password")
    Person toEntity(PersonCreateDTO dto);
}