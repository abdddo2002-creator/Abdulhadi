package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.model.Person;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

// WICHTIG: unmappedTargetPolicy = ReportingPolicy.IGNORE sorgt dafür,
// dass MapStruct nicht meckert, wenn 'phoneNumber' oder 'rolle' im DTO fehlen.
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PersonMapper extends DTOMapper<Person, PersonDTO> {
    // Leer, genau wie im Übungsblatt gefordert!
}