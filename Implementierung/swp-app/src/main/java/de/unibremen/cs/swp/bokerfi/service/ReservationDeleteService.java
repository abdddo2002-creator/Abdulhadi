package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Reservation;
import de.unibremen.cs.swp.bokerfi.persistence.ReservationRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import org.springframework.stereotype.Service;

@Service
public class ReservationDeleteService extends BaseDeleteService<Reservation, ReservationRepository> {

    public ReservationDeleteService(ReservationRepository repository) {
        super(repository);
    }
}
