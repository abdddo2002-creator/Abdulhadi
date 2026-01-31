package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.model.Person;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PersonMapper extends DTOMapper<Person, PersonDTO> {

    @Override
    @Mapping(target = "id",   source = "uuid") // <--- API-id = uuid
    @Mapping(target = "uuid", source = "uuid") // <--- explizit gesetzt
    @Mapping(target = "role",
            expression = "java(entity.getRole() != null ? entity.getRole().name() : null)")
        // firstName, lastName, email, active werden automatisch gemappt
    PersonDTO toDto(Person entity);
}
