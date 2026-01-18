package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.PersonUpdateDTO;
import de.unibremen.cs.swp.bokerfi.model.Person;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        // WICHTIG 1: Ignoriert Felder, die im DTO fehlen (z.B. ID, Email)
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        // WICHTIG 2: Erlaubt partielle Updates (null-Werte im DTO überschreiben nichts)
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
// WICHTIG 3: Muss DTOMapper erweitern, damit er in den BaseUpdateService passt!
public interface PersonUpdateMapper extends DTOMapper<Person, PersonUpdateDTO> {

    // Die Methode wird eigentlich schon von DTOMapper geerbt,
    // aber wir können sie hier explizit stehen lassen, um sicherzugehen.
    Person applyUpdate(PersonUpdateDTO personUpdateDTO, @MappingTarget Person person);
}