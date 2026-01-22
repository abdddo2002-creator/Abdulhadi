package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonDeleteService {

    private final PersonRepository repository;

    public PersonDeleteService(PersonRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void deletePerson(Long uuidToDelete, Long requestingUserUuid) {
        Person requestingUser = repository.findByUuid(requestingUserUuid)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        boolean isSelfDelete = uuidToDelete.equals(requestingUserUuid);
        boolean isAdmin = requestingUser.getRole() == UserRole.ADMIN;

        if (!isAdmin && !isSelfDelete) {
            throw new BokerfiException(BokerfiErrorCode.ACCESS_DENIED);
        }

        if (repository.existsByUuid(uuidToDelete)) {
            repository.deleteByUuid(uuidToDelete);
        } else {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
    }
}
