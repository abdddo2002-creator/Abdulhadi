package de.unibremen.cs.swp.bokerfi.mapper;

import de.unibremen.cs.swp.bokerfi.dto.ReservationDTO;
import de.unibremen.cs.swp.bokerfi.model.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReservationMapper extends DTOMapper<Reservation, ReservationDTO> {

    // HIER ist der Fix aus der Übung (Image_8cb8a6.png):
    // Wir holen die UUIDs aus den verknüpften Objekten.
    @Override
    @Mapping(target = "personUuid", source = "person.uuid")
    @Mapping(target = "facilityUuid", source = "facility.uuid")
    ReservationDTO toDto(Reservation reservation);
}