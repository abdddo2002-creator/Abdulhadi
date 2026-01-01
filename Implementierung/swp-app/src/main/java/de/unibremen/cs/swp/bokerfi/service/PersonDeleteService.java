package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.Optional;

@Service
public class PersonDeleteService {

    private final PersonRepository repository;

    public PersonDeleteService(PersonRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void deleteById(Long uuid) {
        Optional<Person> person = repository.findByUuid(uuid);

        if (person.isPresent()) {
            repository.deleteByUuid(uuid);
        } else {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
    }
}
