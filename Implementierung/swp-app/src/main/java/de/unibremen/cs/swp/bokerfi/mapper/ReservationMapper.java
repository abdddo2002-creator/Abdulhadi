package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.ReservationDTO;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReservationMapper extends DTOMapper<Reservation, ReservationDTO> {

    // WICHTIG: Ohne diese Zeilen sind personUuid und facilityUuid im Frontend NULL!
    // Und wenn sie null sind, filtert dein Frontend die Reservierung raus.
    @Override
    @Mapping(target = "personUuid", source = "person.uuid")
    @Mapping(target = "facilityUuid", source = "facility.uuid")
    ReservationDTO toDto(Reservation reservation);
}