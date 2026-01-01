package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.PersonUpdateDTO;
import de.unibremen.cs.swp.bokerfi.model.Person;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

// WICHTIG: nullValuePropertyMappingStrategy = IGNORE sorgt dafür,
// dass null-Werte im DTO nicht die bestehenden Daten löschen (typisch für PATCH).
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PersonUpdateMapper {

    // Diese Methode kopiert Daten aus dem DTO in die existierende Person-Entity
    Person applyUpdate(PersonUpdateDTO personUpdateDTO,
                     @MappingTarget Person person);
}