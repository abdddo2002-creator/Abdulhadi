package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.model.Person;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring") // WICHTIG: Damit Spring den Mapper erkennt
public interface PersonCreateMapper {
    PersonCreateDTO toDto(Person person);

    @Mapping(target = "id", ignore = true) // Falls das Feld in Person anders heißt, hier anpassen
    @Mapping(target = "uuid", ignore = true)
    // MapStruct warnt bei allen Feldern, die in Person existieren, aber nicht im DTO (z.B. phoneNumber)
    @Mapping(target = "phoneNumber", ignore = true)
    @Mapping(target = "rolle", ignore = true)
    Person toEntity(PersonCreateDTO personCreateDTO);
}
