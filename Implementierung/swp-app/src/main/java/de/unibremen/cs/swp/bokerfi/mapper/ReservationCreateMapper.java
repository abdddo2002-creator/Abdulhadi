package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.ReservationCreateDTO;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReservationCreateMapper extends DTOMapper<Reservation, ReservationCreateDTO> {

    // WICHTIG: Wir ignorieren start/end hier!
    // Wir setzen sie manuell im Service, um Format-Fehler zu vermeiden.
    @Override
    @Mapping(target = "start", ignore = true)
    @Mapping(target = "end", ignore = true)
    Reservation toEntity(ReservationCreateDTO dto);
}