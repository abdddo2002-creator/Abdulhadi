package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonCreateMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import org.springframework.stereotype.Service;

@Service
public class PersonCreateService {

    private final PersonRepository repository;
    private final PersonCreateMapper mapper;

    public PersonCreateService(PersonRepository pRepository, PersonCreateMapper pMapper) {
        this.repository = pRepository;
        this.mapper = pMapper;
    }

    public Person createPerson(final PersonCreateDTO personCreateDTO) {
        return repository.save(mapper.toEntity(personCreateDTO));
    }
}
