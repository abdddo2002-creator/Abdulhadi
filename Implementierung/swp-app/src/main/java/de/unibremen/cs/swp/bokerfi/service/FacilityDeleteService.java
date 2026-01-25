package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.base.BaseDeleteService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class FacilityDeleteService extends BaseDeleteService<Facility, FacilityRepository> {

    private final PersonRepository personRepository;

    public FacilityDeleteService(FacilityRepository repository, PersonRepository personRepository) {
        super(repository);
        this.personRepository = personRepository;
    }

    @Transactional
    public void delete(Long facilityUuid, Long userUuid) {
        if (userUuid == null) {
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }
        Person user = personRepository.findByUuid(userUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ACCESS_DENIED));

        if (user.getRole() != UserRole.ADMIN) {
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }

        super.delete(facilityUuid);
    }
}
